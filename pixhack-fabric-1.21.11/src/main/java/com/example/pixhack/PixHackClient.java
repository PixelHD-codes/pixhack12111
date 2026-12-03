package com.example.pixhack;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class PixHackClient implements ClientModInitializer {
    public static final String MOD_ID = "pixhack";

    public static boolean flyEnabled = false;
    public static boolean paperBypassEnabled = true;
    public static boolean noFallEnabled = true;
    private static int flyTicks = 0;

    private static final KeyBinding.Category PIXHACK_CATEGORY =
        KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pixhack.menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            PIXHACK_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new PixHackScreen());
                }
            }

            ClientPlayerEntity player = client.player;
            if (player == null || client.world == null) return;

            // Survival-Fly + PaperMC Anti-Kick Bypass
            if (flyEnabled) {
                if (!player.getAbilities().allowFlying) {
                    player.getAbilities().allowFlying = true;
                }
                player.getAbilities().flying = true;
                // Moderates Tempo (0.045), damit PaperMC 'moved too quickly' nicht ausloest
                player.getAbilities().setFlySpeed(paperBypassEnabled ? 0.045f : 0.08f);

                if (paperBypassEnabled && !player.isOnGround() && !player.isCreative()) {
                    flyTicks++;
                    // Alle 30 Ticks minimaler Micro-Drop (-0.04) gegen PaperMC/Vanilla Fly-Kick
                    if (flyTicks >= 30) {
                        flyTicks = 0;
                        double x = player.getX();
                        double y = player.getY();
                        double z = player.getZ();
                        if (client.world.isAir(player.getBlockPos().down())) {
                            player.networkHandler.sendPacket(
                                new PlayerMoveC2SPacket.PositionAndOnGround(x, y - 0.04, z, false, false)
                            );
                            player.networkHandler.sendPacket(
                                new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false)
                            );
                        }
                    }
                }
            } else {
                flyTicks = 0;
            }

            // NoFall im Survival
            if (noFallEnabled && player.fallDistance > 2.5 && !player.isCreative()) {
                player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
            }
        });

        // Neon-HUD Overlay (Fabric 1.21.11 HudElementRegistry)
        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), (drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden) return;

            drawContext.drawTextWithShadow(client.textRenderer, "§5§lPIX§d§lHACK §71.21.11 [R-Shift]", 8, 8, 0xFFFFFFFF);
            int y = 20;
            if (flyEnabled) {
                drawContext.drawTextWithShadow(
                    client.textRenderer,
                    "§a• Fly" + (paperBypassEnabled ? " §7(Paper Bypass)" : ""),
                    8, y, 0xFFFFFFFF
                );
                y += 10;
            }
            if (noFallEnabled) {
                drawContext.drawTextWithShadow(client.textRenderer, "§a• NoFall", 8, y, 0xFFFFFFFF);
            }
        });
    }

    public static void toggleFly() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        flyEnabled = !flyEnabled;
        if (flyEnabled) {
            player.getAbilities().allowFlying = true;
            player.getAbilities().flying = true;
            player.sendMessage(
                Text.literal("§d[PixHack] §aSurvival-Fly AN §7(Paper Bypass: " + (paperBypassEnabled ? "AN" : "AUS") + ")"),
                true
            );
        } else {
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().allowFlying = false;
                player.getAbilities().flying = false;
            }
            player.sendMessage(Text.literal("§d[PixHack] §cSurvival-Fly AUS"), true);
        }
    }

    public static void toggleCreative() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        String target = player.isCreative() ? "survival" : "creative";
        player.networkHandler.sendChatCommand("gamemode " + target);
        player.sendMessage(Text.literal("§d[PixHack] §fWechsle zu §b" + target), true);
    }

    public static void teleportTo(double x, double y, double z) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        Vec3d start = player.getEntityPos();
        Vec3d end = new Vec3d(x, y, z);
        double dist = start.distanceTo(end);

        // Kurzstrecke (<= 8 Bloecke): Paket-Step im Survival ohne /tp Befehl
        if (dist <= 8.0) {
            int steps = Math.max(3, (int) Math.ceil(dist / 1.2));
            for (int i = 1; i <= steps; i++) {
                double t = (double) i / steps;
                double sx = start.x + (end.x - start.x) * t;
                double sy = start.y + (end.y - start.y) * t;
                double sz = start.z + (end.z - start.z) * t;
                player.networkHandler.sendPacket(
                    new PlayerMoveC2SPacket.PositionAndOnGround(sx, sy, sz, true, false)
                );
            }
            player.setPosition(x, y, z);
            player.sendMessage(Text.literal("§d[PixHack] §aKurzstrecken-TP ausgefuehrt"), true);
        } else {
            // Langstrecke: Server-TP Befehl (benoetigt OP auf deinem PaperMC Server)
            player.networkHandler.sendChatCommand(String.format("tp %.1f %.1f %.1f", x, y, z));
        }
    }

    public static void teleportToLook() {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        HitResult hit = player.raycast(8.0, 0.0f, false);
        Vec3d pos = hit.getPos();
        teleportTo(pos.x, pos.y + 1.0, pos.z);
    }
}
