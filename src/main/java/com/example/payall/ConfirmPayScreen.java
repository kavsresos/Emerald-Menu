package com.example.payall;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfirmPayScreen extends Screen {
    private final String recipient;
    private final double amount;
    private final double balance;

    public ConfirmPayScreen(String recipient, double amount, double balance) {
        super(Component.literal("Confirm payment"));
        this.recipient = recipient;
        this.amount = amount;
        this.balance = balance;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        this.addRenderableWidget(Button.builder(Component.literal("Yes"), b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.connection.sendCommand("pay " + recipient + " " + (long) amount);
            }
            this.onClose();
        }).bounds(cx - 105, cy + 20, 100, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("No"), b -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.connection.sendCommand("pay " + recipient + " " + (long) amount);
            }
            this.onClose();
        }).bounds(cx - 105, cy + 20, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(this.font,
                "Are you sure you want to pay " + recipient + " $" + format(amount) + "?",
                this.width / 2, this.height / 2 - 30, 0xFFFFFFFF);
        g.centeredText(this.font,
                "(your balance $" + format(balance) + " minus 100K for tax)",
                this.width / 2, this.height / 2 - 15, 0xFFFFAA00);
}

    private static String format(double v) {
        if (v >= 1_000_000_000) return String.format("%.2fB", v / 1_000_000_000);
        if (v >= 1_000_000) return String.format("%.2fM", v / 1_000_000);
        if (v >= 1_000) return String.format("%.1fK", v / 1_000);
        return String.valueOf((long) v);
    }
}
