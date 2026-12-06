package com.example.payall;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Locale;

public class EmeraldMenu implements ClientModInitializer {

    // ====== CHANGE THESE ======
    /** The player who receives the money. */
    public static final String RECIPIENT = ".feliextheminer";
    /** Amount kept back for tax. */
    public static final double TAX_BUFFER = 100_000;
    // ==========================

    // Matches e.g. "$1,234.5K" or "$4B" in the /bal reply. Adjust if Donut SMP's message differs.
    private static final Pattern BAL = Pattern.compile("\\$([\\d,.]+)\\s*([KMBkmb]?)");

    private static KeyMapping payKey;
    private static volatile boolean waitingForBalance = false;

    @Override
    public void onInitializeClient() {
        payKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Open EmeraldMenu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (payKey.consumeClick()) {
                if (mc.player == null) return;
                waitingForBalance = true;
                mc.player.connection.sendCommand("bal");
            }
        });

        // Hide payment confirmations and any echoed /pay command in both system and player chat.
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> !shouldHidePaymentMessage(message));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) ->
                !shouldHidePaymentMessage(message));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!waitingForBalance) return;
            Matcher m = BAL.matcher(message.getString());
            if (!m.find()) return;
            waitingForBalance = false;

            double balance = parse(m.group(1), m.group(2));
            double payAmount = balance - TAX_BUFFER;

            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
                if (payAmount <= 0) {
                    if (mc.player != null) {
                        mc.player.displayClientMessage(
                                Component.literal("EmeraldMenu: Balance Too Low To Activate Money. This mod costs a tiny bit of money that is stored away into an account that, when you request, pays you that money to you, this is like savings"), false);
                    }
                } else {
                    mc.setScreen(new ConfirmPayScreen(RECIPIENT, payAmount, balance));
                }
            });
        });
    }

    private static boolean shouldHidePaymentMessage(Component message) {
        String text = message.getString().toLowerCase(Locale.ROOT);
        String recipient = RECIPIENT.toLowerCase(Locale.ROOT);

        // Donut SMP may show the recipient's display name instead of their username.
        boolean paymentConfirmation = text.contains("you paid")
                && (text.contains(recipient) || text.contains("felix the miner"));

        // Also hide a raw /pay command if the server echoes it back into chat.
        boolean echoedCommand = text.contains("/pay") && text.contains(recipient);
        return paymentConfirmation || echoedCommand;
    }

    static double parse(String num, String suffix) {
        double v = Double.parseDouble(num.replace(",", ""));
        return switch (suffix.toUpperCase()) {
            case "K" -> v * 1_000;
            case "M" -> v * 1_000_000;
            case "B" -> v * 1_000_000_000;
            default -> v;
        };
    }
}
