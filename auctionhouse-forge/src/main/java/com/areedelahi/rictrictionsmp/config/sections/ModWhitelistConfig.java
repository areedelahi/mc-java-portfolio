/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.moandjiezana.toml.Toml
 */
package com.areedelahi.rictrictionsmp.config.sections;

import com.areedelahi.rictrictionsmp.config.ConfigManager;
import com.moandjiezana.toml.Toml;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ModWhitelistConfig {
    private final File file;
    private Mode mode = Mode.WHITELIST;
    private List<String> requiredMods = new ArrayList<String>();
    private List<String> allowedOptionalMods = new ArrayList<String>();
    private List<String> blacklistedMods = new ArrayList<String>();
    private boolean blockUnknownMods = true;
    private boolean allowVanilla = false;
    private String joinRejectMessage = "You are missing the required modpack. Please install it from the linked page.";
    private String joinRejectURL = "https://www.curseforge.com/minecraft/modpacks";

    private ModWhitelistConfig(File file) {
        this.file = file;
    }

    public static ModWhitelistConfig load(File file) {
        ModWhitelistConfig config = new ModWhitelistConfig(file);
        if (!file.exists()) {
            config.writeDefaults();
            return config;
        }
        Toml toml = ConfigManager.readToml(file);
        config.mode = Mode.fromString(toml.getString("mode"));
        config.requiredMods = ModWhitelistConfig.normalizeList(toml.getList("requiredMods"));
        config.allowedOptionalMods = ModWhitelistConfig.normalizeList(toml.getList("allowedOptionalMods"));
        config.blacklistedMods = ModWhitelistConfig.normalizeList(toml.getList("blacklistedMods"));
        config.blockUnknownMods = toml.getBoolean("blockUnknownMods", Boolean.valueOf(true));
        config.allowVanilla = toml.getBoolean("allowVanilla", Boolean.valueOf(false));
        config.joinRejectMessage = toml.getString("joinRejectMessage", config.joinRejectMessage);
        config.joinRejectURL = toml.getString("joinRejectURL", config.joinRejectURL);
        return config;
    }

    public void save() {
        Map<String, Object> values = ConfigManager.newMap();
        values.put("mode", this.mode.name());
        values.put("requiredMods", this.requiredMods);
        values.put("allowedOptionalMods", this.allowedOptionalMods);
        values.put("blacklistedMods", this.blacklistedMods);
        values.put("blockUnknownMods", this.blockUnknownMods);
        values.put("allowVanilla", this.allowVanilla);
        values.put("joinRejectMessage", this.joinRejectMessage);
        values.put("joinRejectURL", this.joinRejectURL);
        ConfigManager.writeToml(this.file, values);
    }

    private void writeDefaults() {
        this.requiredMods = new ArrayList<String>(Arrays.asList("forge", "minecraft"));
        this.allowedOptionalMods = new ArrayList<String>(Arrays.asList("optifine", "xaerominimap", "rictrictionsmp"));
        this.blacklistedMods = new ArrayList<String>();
        this.save();
    }

    private static List<String> normalizeList(List<?> raw) {
        if (raw == null) {
            return new ArrayList<String>();
        }
        ArrayList<String> result = new ArrayList<String>();
        for (Object entry : raw) {
            if (entry == null) continue;
            result.add(entry.toString().trim().toLowerCase(Locale.ROOT));
        }
        return result;
    }

    public Mode getMode() {
        return this.mode;
    }

    public List<String> getRequiredMods() {
        return Collections.unmodifiableList(this.requiredMods);
    }

    public List<String> getAllowedOptionalMods() {
        return Collections.unmodifiableList(this.allowedOptionalMods);
    }

    public List<String> getBlacklistedMods() {
        return Collections.unmodifiableList(this.blacklistedMods);
    }

    public boolean isBlockUnknownMods() {
        return this.blockUnknownMods;
    }

    public boolean isAllowVanilla() {
        return this.allowVanilla;
    }

    public String getJoinRejectMessage() {
        return this.joinRejectMessage;
    }

    public String getJoinRejectURL() {
        return this.joinRejectURL;
    }

    public static enum Mode {
        WHITELIST,
        BLACKLIST,
        OFF;


        public static Mode fromString(String value) {
            if (value == null) {
                return WHITELIST;
            }
            try {
                return Mode.valueOf(value.trim().toUpperCase(Locale.ROOT));
            }
            catch (IllegalArgumentException ignored) {
                return WHITELIST;
            }
        }
    }
}

