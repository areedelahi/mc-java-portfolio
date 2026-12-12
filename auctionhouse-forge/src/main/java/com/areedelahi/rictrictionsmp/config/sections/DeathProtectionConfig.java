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

public class DeathProtectionConfig {
    private final File file;
    private boolean enabled = true;
    private String locketItemId = "variedcommodities:locket";
    private String scrollItemId = "variedcommodities:ancient_scroll";
    private List<String> curseOfPossessionItemIds = new ArrayList<String>();

    private DeathProtectionConfig(File file) {
        this.file = file;
    }

    public static DeathProtectionConfig load(File file) {
        DeathProtectionConfig config = new DeathProtectionConfig(file);
        if (!file.exists()) {
            config.writeDefaults();
            return config;
        }
        Toml toml = ConfigManager.readToml(file);
        config.enabled = toml.getBoolean("enabled", Boolean.valueOf(true));
        config.locketItemId = toml.getString("locketItemId", config.locketItemId);
        config.scrollItemId = toml.getString("scrollItemId", config.scrollItemId);
        config.curseOfPossessionItemIds = DeathProtectionConfig.normalizeList(toml.getList("curseOfPossessionItemIds"));
        return config;
    }

    public void save() {
        Map<String, Object> values = ConfigManager.newMap();
        values.put("enabled", this.enabled);
        values.put("locketItemId", this.locketItemId);
        values.put("scrollItemId", this.scrollItemId);
        values.put("curseOfPossessionItemIds", this.curseOfPossessionItemIds);
        ConfigManager.writeToml(this.file, values);
    }

    private void writeDefaults() {
        this.curseOfPossessionItemIds = new ArrayList<String>(Arrays.asList("bibliocraft:compass", "bibliocraft:deathcompass"));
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

    public boolean isEnabled() {
        return this.enabled;
    }

    public String getLocketItemId() {
        return this.locketItemId;
    }

    public String getScrollItemId() {
        return this.scrollItemId;
    }

    public List<String> getCurseOfPossessionItemIds() {
        return Collections.unmodifiableList(this.curseOfPossessionItemIds);
    }
}

