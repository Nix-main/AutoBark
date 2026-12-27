package dev.ambershadow.autobark.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class Config {
    // Without disableHtmlEscaping, "<3" would be written as "\u003c3".
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("autobark.json");

    /** Matches any position except the middle of a word. */
    private static final String WORD_EDGE = "(?!(?<=[\\p{L}\\p{N}])[\\p{L}\\p{N}])";

    public boolean bark = true;
    public boolean enabled = true;

    public List<String> triggers = List.of(
            "mrrow",
            "purr",
            "mrrp",
            "meow",
            "meows",
            "arf",
            "awruff",
            "awruf",
            "awrf",
            "awa",
            "awoo",
            "woof"
    );

    public List<String> barks = List.of(
            "woof",
            "arf",
            "awruf",
            "awooo",
            "awruff arf",
            "awrf",
            "awawawa",
            "awruff arf arffff"
    );
    public List<String> barkSuffixes = List.of(
            ":3",
            "<3",
            ">~<",
            "^^"
    );
    public List<String> meows = List.of(
            "meow",
            "mrrow",
            "mrrp",
            "mrrow mrrp~",
            "purrr!",
            "mrreow~"
    );
    public List<String> meowSuffixes = List.of(
            ":3",
            ">~<",
            ">w<",
            "^-^"
    );

    private transient List<Pattern> triggerPatterns = List.of();

    /**
     * Reads the config file and adds any settings missing from it, creating it if needed.
     * Throws if the file has a mistake in it, leaving it untouched so no edits are lost.
     */
    public static Config load() throws IOException {
        Config config = null;
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                config = GSON.fromJson(reader, Config.class);
            } catch (JsonParseException e) {
                Throwable reason = e.getCause() == null ? e : e.getCause();
                throw new IOException(String.valueOf(reason.getMessage()).lines().findFirst().orElse(""), e);
            }
        }
        if (config == null)
            config = new Config();

        config.triggers = withoutNulls(config.triggers);
        config.barks = withoutNulls(config.barks);
        config.barkSuffixes = withoutNulls(config.barkSuffixes);
        config.meows = withoutNulls(config.meows);
        config.meowSuffixes = withoutNulls(config.meowSuffixes);
        config.triggerPatterns = config.triggers.stream()
                .map(String::strip)
                .filter(trigger -> !trigger.isEmpty())
                .map(Config::triggerPattern)
                .toList();
        config.save();
        return config;
    }

    public boolean isTriggeredBy(String message) {
        return triggerPatterns.stream().anyMatch(pattern -> pattern.matcher(message).find());
    }

    public void save() {
        try (Writer writer = Files.newBufferedWriter(PATH)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            AutoBarkClient.LOGGER.error("Failed to save {}", PATH, e);
        }
    }

    /** Matches whole words in any case, allowing a trigger's own letters around it: "meowww" and "awawawa", but not "away". */
    private static Pattern triggerPattern(String trigger) {
        String literal = Pattern.quote(trigger);
        String extraLetters = "[" + literal + "]*";
        return Pattern.compile(WORD_EDGE + extraLetters + literal + extraLetters + WORD_EDGE,
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /** Gson reads a trailing comma as an extra null entry. */
    private static List<String> withoutNulls(List<String> list) {
        return list == null ? List.of() : list.stream().filter(Objects::nonNull).toList();
    }
}
