package com.areedelahi.modwhitelist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.util.HashSet;
import java.util.Set;

public class WhitelistConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static File configFile;
    private static Set<String> whitelistedMods = new HashSet<>();

    public static void init(File configDir) {
        File dir = new File(configDir, ModWhitelist.MODID);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        configFile = new File(dir, "whitelist.json");
        load();
    }

    public static void load() {
        if (!configFile.exists()) {
            // Create default whitelist
            whitelistedMods.clear();
            whitelistedMods.add("optifine");
            whitelistedMods.add("xaerominimap");
            whitelistedMods.add("itemphysic");
            whitelistedMods.add("chunkat"); // Examples
            save();
        } else {
            try (Reader reader = new FileReader(configFile)) {
                Set<String> loadedMods = GSON.fromJson(reader, new TypeToken<Set<String>>() {}.getType());
                if (loadedMods != null) {
                    whitelistedMods.clear();
                    for(String mod : loadedMods) {
                        whitelistedMods.add(mod.toLowerCase());
                    }
                }
            } catch (IOException e) {
                ModWhitelist.getLogger().error("Failed to load whitelist.json", e);
            }
        }
    }

    public static void save() {
        try (Writer writer = new FileWriter(configFile)) {
            GSON.toJson(whitelistedMods, writer);
        } catch (IOException e) {
            ModWhitelist.getLogger().error("Failed to save whitelist.json", e);
        }
    }

    public static boolean isWhitelisted(String modId) {
        return whitelistedMods.contains(modId.toLowerCase());
    }

    public static Set<String> getWhitelistedMods() {
        return new HashSet<>(whitelistedMods);
    }
}
