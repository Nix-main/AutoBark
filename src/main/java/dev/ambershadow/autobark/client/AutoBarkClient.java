package dev.ambershadow.autobark.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;


public class AutoBarkClient implements ClientModInitializer {

    // §2Guild
    // §bCo-op
    // §9Party
    private static final String[] triggers = {
            "mrrow",
            "purr",
            "mrrp",
            "meow",
            "arf",
            "awruff",
            "awruf",
            "awrf",
            "awa",
            "awoo",
            "woof"
    };

    private static final String[] barks = {
            "woof",
            "arf",
            "awruf",
            "awooo",
            "awruff arf",
            "awrf",
            "awawawa",
            "awruff arf arffff"
    };

    private static final String[] barkSuffixes = {
            ":3",
            "<3",
            ">~<",
            "^^",
    };

    private static final String[] meows = {
            "meow",
            "mrrow",
            "mrrp",
            "mrrow mrrp~",
            "purrr!",
            "mrreow~",
    };

    private static final String[] meowSuffixes = {
            ":3",
            ">~<",
            ">w<",
            "^-^",
    };

    public static Config config;
    private boolean nextTick = false;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            dispatcher.register(
                    ClientCommandManager.literal("autobark")
                            .executes((ctx) -> {
                                nextTick = true;
                                return 0;
                            }));
            dispatcher.register(
                    ClientCommandManager.literal("ab")
                            .executes((ctx) -> {
                                nextTick = true;
                                return 0;
                            }));
        });

        ClientTickEvents.END_CLIENT_TICK.register((client) -> {
            if (nextTick) {
                client.setScreen(new SettingsScreen());
                nextTick = false;
            }
        });
        AtomicLong lastMessage = new AtomicLong(0L);
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!config.enabled)
                return;
            if ((System.currentTimeMillis() - lastMessage.get()) > 1000){
                LocalPlayer player;
                if ((player = Minecraft.getInstance().player) == null)
                    return;
                String literal = message.getString();
                String[] splits = literal.replace("> ", "").split(" ");
                String username;
                try {
                    username = splits[1];
                    if (splits[1].toLowerCase().contains("vip") || splits[1].toLowerCase().contains("mvp"))
                        username = splits[2];
                } catch (ArrayIndexOutOfBoundsException ignored){
                    return;
                }
                if (literal.toLowerCase().contains(player.getPlainTextName().toLowerCase()))
                    return;
                boolean isValid = false;
                for (String string : triggers){
                    if (literal.replace(username, "").contains(string)) {
                        isValid = true;
                        break;
                    }
                }
                if (isValid){
                    String msg = config.bark ? getRandomBark() : getRandomMeow();
                    lastMessage.set(System.currentTimeMillis());
                    if (!literal.contains(":"))
                        return;
                    if (literal.startsWith("§2Guild"))
                        player.connection.sendCommand("gc " + msg);
                    else if (literal.startsWith("§9Party"))
                        player.connection.sendCommand("pc " + msg);
                    else if (literal.startsWith("From"))
                        player.connection.sendCommand("msg " + username.replaceAll(":", "") + " " + msg);
                    else
                        player.connection.sendChat(msg);
                }
            }
        });
    }


    public static String getRandomBark(){
        Random random = new Random();
        String bark = barks[random.nextInt(barks.length)];
        String suffix = barkSuffixes[random.nextInt(barkSuffixes.length)];
        return bark + " " + suffix;
    }

    public static String getRandomMeow(){
        Random random = new Random();
        String meow = meows[random.nextInt(meows.length)];
        String suffix = meowSuffixes[random.nextInt(meowSuffixes.length)];
        return meow + " " + suffix;
    }
}