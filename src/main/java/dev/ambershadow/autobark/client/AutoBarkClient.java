package dev.ambershadow.autobark.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Random;

public class AutoBarkClient implements ClientModInitializer {
    static final Logger LOGGER = LoggerFactory.getLogger("AutoBark");

    private static final long COOLDOWN_MS = 1000;
    private static final Random RANDOM = new Random();

    public static Config config;

    /** When we last replied, or said a trigger ourselves. */
    private long lastSpoke;

    @Override
    public void onInitializeClient() {
        try {
            config = Config.load();
        } catch (IOException e) {
            LOGGER.error("Can't read autobark.json, so AutoBark is off until it's fixed", e);
            config = new Config();
            config.enabled = false;
        }

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
                ClientCommands.literal("autobark").executes(ctx -> {
                    // Reload first so edits made while playing apply, and aren't overwritten by the settings screen.
                    try {
                        config = Config.load();
                    } catch (IOException e) {
                        LOGGER.error("Can't read autobark.json", e);
                        ctx.getSource().sendError(Component.literal("Can't read autobark.json: " + e.getMessage()));
                        return 0;
                    }

                    // Deferred because the chat screen closes itself after running the command.
                    Minecraft client = ctx.getSource().getClient();
                    client.schedule(() -> client.gui.setScreen(new SettingsScreen()));
                    return 0;
                })));

        ClientReceiveMessageEvents.GAME.register(this::onGameMessage);
        ClientSendMessageEvents.CHAT.register(this::onSendMessage);
        ClientSendMessageEvents.COMMAND.register(this::onSendMessage);
    }

    /**
     * Starts the cooldown when we say a trigger, so we don't reply to our own message when the server sends it back.
     * Checking the sender isn't enough, because it's a different name while using /nick.
     */
    private void onSendMessage(String message) {
        if (config.isTriggeredBy(message))
            lastSpoke = System.currentTimeMillis();
    }

    private void onGameMessage(Component message, boolean overlay) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!config.enabled || player == null || System.currentTimeMillis() - lastSpoke <= COOLDOWN_MS)
            return;

        String text = ChatFormatting.stripFormatting(message.getString());
        int separator = text.indexOf(": ");
        if (separator < 0)
            return;

        // Skip our own messages. "To Name: message" is the echo of a private message we sent.
        List<String> sender = List.of(text.substring(0, separator).split(" "));
        if (text.startsWith("To ") || sender.contains(player.getPlainTextName()))
            return;

        // Only search what was said, so names and ranks can't trigger a reply.
        if (!config.isTriggeredBy(text.substring(separator + 2)))
            return;

        String reply = randomReply();
        if (reply.isEmpty())
            return;

        lastSpoke = System.currentTimeMillis();
        player.connection.sendCommand(StringUtil.trimChatMessage(replyCommand(text) + " " + reply));
    }

    /** Returns the Hypixel command that sends one message to the channel the given message came from. */
    private static String replyCommand(String text) {
        if (text.startsWith("Guild > "))
            return "gc";
        if (text.startsWith("Officer > "))
            return "oc";
        if (text.startsWith("Party > "))
            return "pc";
        if (text.startsWith("Co-op > "))
            return "cc";
        if (text.startsWith("From "))
            return "r";
        return "ac";
    }

    private static String randomReply() {
        String reply = config.bark
                ? pick(config.barks) + " " + pick(config.barkSuffixes)
                : pick(config.meows) + " " + pick(config.meowSuffixes);
        // Servers kick players for sending colour codes or control characters.
        return StringUtil.filterText(ChatFormatting.stripFormatting(reply)).strip();
    }

    private static String pick(List<String> options) {
        return options.isEmpty() ? "" : options.get(RANDOM.nextInt(options.size()));
    }
}
