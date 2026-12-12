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
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CombatConfig {
    private final File file;
    private boolean enabled = true;
    private int combatDurationSeconds = 20;
    private String enterCombatMessage = "You entered combat for %d seconds.";
    private String actionBarFormat = "Combat: %ds";
    private String logoutBroadcastMessage = "&c%player% combat logged!";
    private String blockedCommandMessage = "&cYou cannot use that command while in combat.";
    private List<String> blockedCommandsDuringCombat = new ArrayList<String>(Arrays.asList("home", "spawn", "tpa", "tpaccept", "tpdeny", "warp", "back", "rtp", "suicide", "kill"));

    private CombatConfig(File file) {
        this.file = file;
    }

    public static CombatConfig load(File file) {
        CombatConfig config = new CombatConfig(file);
        if (!file.exists()) {
            config.save();
            return config;
        }
        Toml toml = ConfigManager.readToml(file);
        config.enabled = toml.getBoolean("enabled", Boolean.valueOf(true));
        config.combatDurationSeconds = toml.getLong("combatDurationSeconds", Long.valueOf(20L)).intValue();
        config.enterCombatMessage = toml.getString("enterCombatMessage", config.enterCombatMessage);
        config.actionBarFormat = toml.getString("actionBarFormat", config.actionBarFormat);
        config.logoutBroadcastMessage = toml.getString("logoutBroadcastMessage", config.logoutBroadcastMessage);
        config.blockedCommandMessage = toml.getString("blockedCommandMessage", config.blockedCommandMessage);
        List blocked = toml.getList("blockedCommandsDuringCombat");
        if (blocked != null && !blocked.isEmpty()) {
            config.blockedCommandsDuringCombat = CombatConfig.normalizeCommands(blocked);
        }
        return config;
    }

    public void save() {
        Map<String, Object> values = ConfigManager.newMap();
        values.put("enabled", this.enabled);
        values.put("combatDurationSeconds", this.combatDurationSeconds);
        values.put("enterCombatMessage", this.enterCombatMessage);
        values.put("actionBarFormat", this.actionBarFormat);
        values.put("logoutBroadcastMessage", this.logoutBroadcastMessage);
        values.put("blockedCommandMessage", this.blockedCommandMessage);
        values.put("blockedCommandsDuringCombat", this.blockedCommandsDuringCombat);
        ConfigManager.writeToml(this.file, values);
    }

    private static List<String> normalizeCommands(List<String> commands) {
        ArrayList<String> normalized = new ArrayList<String>();
        for (String command : commands) {
            if (command == null || command.trim().isEmpty()) continue;
            String value = command.trim().toLowerCase(Locale.ROOT);
            if (value.startsWith("/")) {
                value = value.substring(1);
            }
            normalized.add(value);
        }
        return normalized;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public int getCombatDurationSeconds() {
        return this.combatDurationSeconds;
    }

    public String getEnterCombatMessage() {
        return this.enterCombatMessage;
    }

    public String getActionBarFormat() {
        return this.actionBarFormat;
    }

    public String getLogoutBroadcastMessage() {
        return this.logoutBroadcastMessage;
    }

    public String getBlockedCommandMessage() {
        return this.blockedCommandMessage;
    }

    public List<String> getBlockedCommandsDuringCombat() {
        return this.blockedCommandsDuringCombat;
    }
}

