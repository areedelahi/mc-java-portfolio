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
import java.util.Map;

public class AuctionConfig {
    private final File file;
    private boolean enabled = true;
    private int pvpGemReward = 10;
    private int pvpRewardCooldownMinutes = 30;
    private String serverIp = "play.3riction.com";
    private String serverRegion = "NA East";
    private String keyallDisplay = "Soon";
    private String scoreboardTitle = "&1&l  &9&l3RICTION&b&l  ";
    private List<String> scoreboardLines = AuctionConfig.defaultScoreboardLines();
    private String tabListFormat = "&e%player% &7| &a$%cash% &d%gems% &cK%kills% &6D%deaths%";
    private String searchPlaceholder = "";
    private boolean overrideAuctionHouseScoreboard = true;
    private String legacyAuctionDataPath = "auctionhouse/data.json";

    private AuctionConfig(File file) {
        this.file = file;
    }

    private static List<String> defaultScoreboardLines() {
        return new ArrayList<String>(Arrays.asList("", "&a&l$ &fMoney &a%cash_formatted%", "&d&l* &fShards &d%gems%", "&cKills &4%kills%", "&6Deaths &e%deaths%", "&bKeyall &3%keyall%", "&ePlaytime &6%playtime_hours%h %playtime_minutes%m", "", "&7%server_region% &8(&b%ping%&7ms)"));
    }

    public static AuctionConfig load(File file) {
        AuctionConfig config = new AuctionConfig(file);
        if (!file.exists()) {
            config.save();
            return config;
        }
        Toml toml = ConfigManager.readToml(file);
        config.enabled = toml.getBoolean("enabled", Boolean.valueOf(true));
        config.pvpGemReward = toml.getLong("pvpGemReward", Long.valueOf(10L)).intValue();
        config.pvpRewardCooldownMinutes = toml.getLong("pvpRewardCooldownMinutes", Long.valueOf(30L)).intValue();
        config.serverIp = toml.getString("serverIp", config.serverIp);
        config.serverRegion = toml.getString("serverRegion", config.serverRegion);
        config.keyallDisplay = toml.getString("keyallDisplay", config.keyallDisplay);
        config.scoreboardTitle = toml.getString("scoreboardTitle", config.scoreboardTitle);
        config.tabListFormat = toml.getString("tabListFormat", config.tabListFormat);
        config.searchPlaceholder = toml.getString("searchPlaceholder", config.searchPlaceholder);
        config.overrideAuctionHouseScoreboard = toml.getBoolean("overrideAuctionHouseScoreboard", Boolean.valueOf(true));
        config.legacyAuctionDataPath = toml.getString("legacyAuctionDataPath", config.legacyAuctionDataPath);
        List lines = toml.getList("scoreboardLines");
        if (lines != null && !lines.isEmpty()) {
            config.scoreboardLines = new ArrayList<String>(lines);
        }
        return config;
    }

    public void save() {
        Map<String, Object> values = ConfigManager.newMap();
        values.put("enabled", this.enabled);
        values.put("pvpGemReward", this.pvpGemReward);
        values.put("pvpRewardCooldownMinutes", this.pvpRewardCooldownMinutes);
        values.put("serverIp", this.serverIp);
        values.put("serverRegion", this.serverRegion);
        values.put("keyallDisplay", this.keyallDisplay);
        values.put("scoreboardTitle", this.scoreboardTitle);
        values.put("scoreboardLines", this.scoreboardLines);
        values.put("tabListFormat", this.tabListFormat);
        values.put("searchPlaceholder", this.searchPlaceholder);
        values.put("overrideAuctionHouseScoreboard", this.overrideAuctionHouseScoreboard);
        values.put("legacyAuctionDataPath", this.legacyAuctionDataPath);
        ConfigManager.writeToml(this.file, values);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public int getPvpGemReward() {
        return this.pvpGemReward;
    }

    public int getPvpRewardCooldownMinutes() {
        return this.pvpRewardCooldownMinutes;
    }

    public String getServerIp() {
        return this.serverIp;
    }

    public String getServerRegion() {
        return this.serverRegion;
    }

    public String getKeyallDisplay() {
        return this.keyallDisplay;
    }

    public String getScoreboardTitle() {
        return this.scoreboardTitle;
    }

    public List<String> getScoreboardLines() {
        return this.scoreboardLines;
    }

    public String getTabListFormat() {
        return this.tabListFormat;
    }

    public String getSearchPlaceholder() {
        return this.searchPlaceholder;
    }

    public boolean isOverrideAuctionHouseScoreboard() {
        return this.overrideAuctionHouseScoreboard;
    }

    public String getLegacyAuctionDataPath() {
        return this.legacyAuctionDataPath;
    }
}

