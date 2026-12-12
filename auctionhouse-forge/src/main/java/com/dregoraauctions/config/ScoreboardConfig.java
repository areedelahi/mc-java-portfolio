package com.dregoraauctions.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;

public class ScoreboardConfig {

    private boolean enabled = true;
    private String title = "\u00a7e\u00a7lAuctionHouse";
    private String line1 = "\u00a7eDregora SMP";
    private String line2 = "\u00a773riction.com";
    private String line3 = "";
    private String coinPrefix = "\u00a7a$";
    private String gemSuffix = " \u00a7bGems";
    private String killPrefix = "\u00a7cKills: \u00a7f";
    private String deathPrefix = "\u00a77Deaths: \u00a7f";

    private File configDir;

    /**
     * @param worldDir  The world save directory (e.g. server.getWorld(0).getSaveHandler().getWorldDirectory()).
     *                  Must not be null — called during FMLServerStartingEvent when the world is loaded.
     */
    public void init(File worldDir) {
        configDir = new File(worldDir, "auctionhouse");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        loadConfig();
    }

    private void loadConfig() {
        File file = new File(configDir, "scoreboard.json");
        if (!file.exists()) {
            createDefaultConfig(file);
        }

        try (Reader reader = new FileReader(file)) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            if (json.has("enabled")) enabled = json.get("enabled").getAsBoolean();
            if (json.has("title")) title = json.get("title").getAsString().replace('&', '\u00a7');
            if (json.has("line1")) line1 = json.get("line1").getAsString().replace('&', '\u00a7');
            if (json.has("line2")) line2 = json.get("line2").getAsString().replace('&', '\u00a7');
            if (json.has("line3")) line3 = json.get("line3").getAsString().replace('&', '\u00a7');
            if (json.has("coinPrefix")) coinPrefix = json.get("coinPrefix").getAsString().replace('&', '\u00a7');
            if (json.has("gemSuffix")) gemSuffix = json.get("gemSuffix").getAsString().replace('&', '\u00a7');
            if (json.has("killPrefix")) killPrefix = json.get("killPrefix").getAsString().replace('&', '\u00a7');
            if (json.has("deathPrefix")) deathPrefix = json.get("deathPrefix").getAsString().replace('&', '\u00a7');
        } catch (Exception e) {
            System.err.println("[AuctionHouse] Error loading scoreboard.json: " + e.getMessage());
        }
    }

    private void createDefaultConfig(File file) {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("title", title);
        json.addProperty("line1", line1);
        json.addProperty("line2", line2);
        json.addProperty("line3", line3);
        json.addProperty("coinPrefix", coinPrefix);
        json.addProperty("gemSuffix", gemSuffix);
        json.addProperty("killPrefix", killPrefix);
        json.addProperty("deathPrefix", deathPrefix);

        try (Writer writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("[AuctionHouse] Error creating default scoreboard.json: " + e.getMessage());
        }
    }

    public boolean isEnabled() { return enabled; }
    public String getTitle() { return title; }
    public String getLine1() { return line1; }
    public String getLine2() { return line2; }
    public String getLine3() { return line3; }
    public String getCoinPrefix() { return coinPrefix; }
    public String getGemSuffix() { return gemSuffix; }
    public String getKillPrefix() { return killPrefix; }
    public String getDeathPrefix() { return deathPrefix; }

    public void reloadConfig() {
        loadConfig();
    }
}
