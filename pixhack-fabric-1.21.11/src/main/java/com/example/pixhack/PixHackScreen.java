package com.example.pixhack;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class PixHackScreen extends Screen {
    private TextFieldWidget xField;
    private TextFieldWidget yField;
    private TextFieldWidget zField;

    public PixHackScreen() {
        super(Text.literal("PIX HACK - Hacker Packet"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = this.height / 2 - 90;
        int w = 180;

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Survival-Fly: " + (PixHackClient.flyEnabled ? "§aAN" : "§cAUS")),
            btn -> {
                PixHackClient.toggleFly();
                btn.setMessage(Text.literal("Survival-Fly: " + (PixHackClient.flyEnabled ? "§aAN" : "§cAUS")));
            }
        ).dimensions(cx - w / 2, top, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("PaperMC Bypass: " + (PixHackClient.paperBypassEnabled ? "§aAN" : "§cAUS")),
            btn -> {
                PixHackClient.paperBypassEnabled = !PixHackClient.paperBypassEnabled;
                btn.setMessage(Text.literal("PaperMC Bypass: " + (PixHackClient.paperBypassEnabled ? "§aAN" : "§cAUS")));
            }
        ).dimensions(cx - w / 2, top + 24, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("NoFall: " + (PixHackClient.noFallEnabled ? "§aAN" : "§cAUS")),
            btn -> {
                PixHackClient.noFallEnabled = !PixHackClient.noFallEnabled;
                btn.setMessage(Text.literal("NoFall: " + (PixHackClient.noFallEnabled ? "§aAN" : "§cAUS")));
            }
        ).dimensions(cx - w / 2, top + 48, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("§bCreative / Survival umschalten"),
            btn -> {
                PixHackClient.toggleCreative();
                this.close();
            }
        ).dimensions(cx - w / 2, top + 74, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("§dBlick-TP (bis 8 Bloecke)"),
            btn -> {
                PixHackClient.teleportToLook();
                this.close();
            }
        ).dimensions(cx - w / 2, top + 98, w, 20).build());

        int fieldY = top + 132;
        int px = this.client != null && this.client.player != null ? (int) this.client.player.getX() : 0;
        int py = this.client != null && this.client.player != null ? (int) this.client.player.getY() : 80;
        int pz = this.client != null && this.client.player != null ? (int) this.client.player.getZ() : 0;

        this.xField = new TextFieldWidget(this.textRenderer, cx - 90, fieldY, 56, 20, Text.literal("X"));
        this.xField.setText(String.valueOf(px));
        this.addDrawableChild(this.xField);

        this.yField = new TextFieldWidget(this.textRenderer, cx - 28, fieldY, 56, 20, Text.literal("Y"));
        this.yField.setText(String.valueOf(py));
        this.addDrawableChild(this.yField);

        this.zField = new TextFieldWidget(this.textRenderer, cx + 34, fieldY, 56, 20, Text.literal("Z"));
        this.zField.setText(String.valueOf(pz));
        this.addDrawableChild(this.zField);

        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("§aZu Koordinaten teleportieren"),
            btn -> {
                try {
                    double tx = Double.parseDouble(this.xField.getText().trim());
                    double ty = Double.parseDouble(this.yField.getText().trim());
                    double tz = Double.parseDouble(this.zField.getText().trim());
                    PixHackClient.teleportTo(tx, ty, tz);
                    this.close();
                } catch (NumberFormatException ignored) {
                }
            }
        ).dimensions(cx - w / 2, fieldY + 26, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);
        int cx = this.width / 2;
        int top = this.height / 2 - 115;

        // Neon-Purple Panel
        context.fill(cx - 108, top - 6, cx + 108, top + 206, 0xDD12081F);
        context.drawStrokedRectangle(cx - 108, top - 6, 216, 212, 0xFFB84DFF);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        int top = this.height / 2 - 115;

        context.drawCenteredTextWithShadow(this.textRenderer, "§5§lPIX §d§lHACK §71.21.11", cx, top + 6, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, "§7Koordinaten (X / Y / Z):", cx, top + 145, 0xFFAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
