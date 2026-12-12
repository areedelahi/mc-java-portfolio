/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 */
package com.areedelahi.rictrictionsmp.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.areedelahi.rictrictionsmp.RICtionSMPMod;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public final class JsonStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private JsonStorage() {
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static <T> T load(File file, Class<T> type, T defaultValue) {
        if (!file.exists()) {
            JsonStorage.save(file, defaultValue);
            return defaultValue;
        }
        try (FileReader reader = new FileReader(file);){
            T loaded = GSON.fromJson((Reader)reader, type);
            T object = loaded == null ? defaultValue : loaded;
            return object;
        }
        catch (Exception e) {
            RICtionSMPMod.getLogger().error("Failed to load JSON {}. Using defaults and backing up corrupt file.", (Object)file.getName(), (Object)e);
            JsonStorage.backupCorruptFile(file);
            JsonStorage.save(file, defaultValue);
            return defaultValue;
        }
    }

    public static void save(File file, Object data) {
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            File temp = new File(file.getParentFile(), file.getName() + ".tmp");
            try (FileWriter writer = new FileWriter(temp);){
                GSON.toJson(data, (Appendable)writer);
            }
            Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (IOException e) {
            RICtionSMPMod.getLogger().error("Failed to save JSON {}", (Object)file.getName(), (Object)e);
        }
    }

    private static void backupCorruptFile(File file) {
        try {
            File backup = new File(file.getParentFile(), file.getName() + ".corrupt-" + System.currentTimeMillis());
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            RICtionSMPMod.getLogger().warn("Backed up corrupt file to {}", (Object)backup.getAbsolutePath());
        }
        catch (IOException e) {
            RICtionSMPMod.getLogger().error("Failed to back up corrupt file {}", (Object)file.getName(), (Object)e);
        }
    }

    public static Gson gson() {
        return GSON;
    }
}

