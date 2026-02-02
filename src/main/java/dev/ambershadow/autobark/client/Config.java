package dev.ambershadow.autobark.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public boolean bark = true;
    public boolean enabled = true;
    public static Config load() {
        File file = new File(FabricLoader.getInstance().getConfigDir().toFile(), "autobark.json");
        try (FileReader reader = new FileReader(file)) {
            return GSON.fromJson(reader, Config.class);
        } catch (IOException e) {
            Config config = new Config();
            config.save();
            return config;
        }
    }

    public void save() {
        File file = new File(FabricLoader.getInstance().getConfigDir().toFile(), "autobark.json");
        file.getParentFile().mkdirs();
        System.out.println(file.toPath().toAbsolutePath());
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}