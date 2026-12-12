package com.lifesteal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lifesteal.LifestealMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LifestealConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static LifestealConfig INSTANCE;

    public boolean enabled = true;

    public int startingHearts = 10;

    public int maxHearts = 20;

    public int minHearts = 0;

    public int heartsPerKill = 1;

    public boolean banOnZeroHearts = true;

    public boolean allowHeartCrafting = true;

    public int heartCrystalValue = 1;

    public boolean reviveBeaconEnabled = true;

    public int reviveStartingHearts = 1;

    public static LifestealConfig getInstance() {
        if (INSTANCE == null) {
            load();
        }
        return INSTANCE;
    }

    public static void load() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        Path configFile = configDir.resolve("lifesteal.json");

        if (Files.exists(configFile)) {
            try {
                String json = Files.readString(configFile);
                INSTANCE = GSON.fromJson(json, LifestealConfig.class);
                LifestealMod.LOGGER.info("Loaded Lifesteal config from {}", configFile);
            } catch (IOException e) {
                LifestealMod.LOGGER.error("Failed to load Lifesteal config, using defaults", e);
                INSTANCE = new LifestealConfig();
            }
        } else {
            INSTANCE = new LifestealConfig();
            save();
            LifestealMod.LOGGER.info("Created default Lifesteal config at {}", configFile);
        }
    }

    public static void save() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        Path configFile = configDir.resolve("lifesteal.json");

        try {
            Files.createDirectories(configDir);
            Files.writeString(configFile, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            LifestealMod.LOGGER.error("Failed to save Lifesteal config", e);
        }
    }

    public static void reload() {
        load();
    }
}
