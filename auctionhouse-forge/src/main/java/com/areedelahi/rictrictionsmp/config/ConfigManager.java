/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.moandjiezana.toml.Toml
 *  com.moandjiezana.toml.TomlWriter
 */
package com.areedelahi.rictrictionsmp.config;

import com.areedelahi.rictrictionsmp.RICtionSMPMod;
import com.areedelahi.rictrictionsmp.config.sections.AuctionConfig;
import com.areedelahi.rictrictionsmp.config.sections.CombatConfig;
import com.areedelahi.rictrictionsmp.config.sections.DeathProtectionConfig;
import com.areedelahi.rictrictionsmp.config.sections.FastHopperConfig;
import com.areedelahi.rictrictionsmp.config.sections.ModWhitelistConfig;
import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

public final class ConfigManager {
    private static final String CONFIG_DIR = "rictrictionsmp";
    private static File configRoot;
    private static ModWhitelistConfig modWhitelistConfig;
    private static DeathProtectionConfig deathProtectionConfig;
    private static CombatConfig combatConfig;
    private static AuctionConfig auctionConfig;
    private static FastHopperConfig fastHopperConfig;

    private ConfigManager() {
    }

    public static void init(File forgeConfigDir) {
        configRoot = new File(forgeConfigDir, CONFIG_DIR);
        if (!configRoot.exists() && !configRoot.mkdirs()) {
            RICtionSMPMod.getLogger().error("Failed to create config directory: {}", (Object)configRoot.getAbsolutePath());
        }
        modWhitelistConfig = ModWhitelistConfig.load(new File(configRoot, "mod_whitelist.toml"));
        deathProtectionConfig = DeathProtectionConfig.load(new File(configRoot, "death_protection.toml"));
        combatConfig = CombatConfig.load(new File(configRoot, "combat.toml"));
        auctionConfig = AuctionConfig.load(new File(configRoot, "auction.toml"));
        fastHopperConfig = FastHopperConfig.load(new File(configRoot, "fast_hopper.toml"));
    }

    public static void saveAll() {
        modWhitelistConfig.save();
        if (combatConfig != null) combatConfig.save();
        if (auctionConfig != null) auctionConfig.save();
        if (fastHopperConfig != null) fastHopperConfig.save();
    }

    public static ModWhitelistConfig getModWhitelist() {
        return modWhitelistConfig;
    }

    public static DeathProtectionConfig getDeathProtection() {
        return deathProtectionConfig;
    }

    public static CombatConfig getCombat() {
        return combatConfig;
    }

    public static AuctionConfig getAuction() {
        return auctionConfig;
    }

    public static FastHopperConfig getFastHopper() {
        return fastHopperConfig;
    }

    public static File getConfigRoot() {
        return configRoot;
    }

    public static Toml readToml(File file) {
        if (!file.exists()) {
            return new Toml();
        }
        try {
            String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            return new Toml().read(content);
        }
        catch (Exception e) {
            RICtionSMPMod.getLogger().error("Failed to read config {}. Using defaults and backing up corrupt file.", (Object)file.getName(), (Object)e);
            ConfigManager.backupCorruptConfig(file);
            return new Toml();
        }
    }

    private static void backupCorruptConfig(File file) {
        try {
            File backup = new File(file.getParentFile(), file.getName() + ".corrupt-" + System.currentTimeMillis());
            Files.copy(file.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
            RICtionSMPMod.getLogger().warn("Backed up corrupt config to {}", (Object)backup.getAbsolutePath());
        }
        catch (IOException ioException) {
            RICtionSMPMod.getLogger().error("Failed to back up corrupt config {}", (Object)file.getName(), (Object)ioException);
        }
    }

    public static void writeToml(File file, Map<String, Object> values) {
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            TomlWriter writer = new TomlWriter();
            writer.write(values, file);
        }
        catch (IOException e) {
            RICtionSMPMod.getLogger().error("Failed to write config {}", (Object)file.getName(), (Object)e);
        }
    }

    public static Map<String, Object> newMap() {
        return new HashMap<String, Object>();
    }
}

