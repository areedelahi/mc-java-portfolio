package com.dregoraauctions.config;

import com.google.gson.*;
import net.minecraftforge.common.DimensionManager;

import java.io.*;
import java.util.*;

public class RankManager {

    private int defaultGemsPerHour = 1;
    private final Map<String, Integer> rankGemsPerHour = new LinkedHashMap<>();
    private final Map<UUID, String> playerRanks = new HashMap<>();

    private File configDir;

    public void init() {
        File serverDir = DimensionManager.getCurrentSaveRootDirectory();
        if (serverDir == null) {

            serverDir = new File(".");
        }
        configDir = new File(serverDir, "auctionhouse");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        loadRankConfig();
        loadPlayerRanks();
    }

    private void loadRankConfig() {
        File file = new File(configDir, "ranks.json");
        if (!file.exists()) {
            createDefaultRankConfig(file);
        }

        try (Reader reader = new FileReader(file)) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();

            defaultGemsPerHour = json.has("defaultGemsPerHour")
                    ? json.get("defaultGemsPerHour").getAsInt() : 1;

            rankGemsPerHour.clear();
            if (json.has("ranks")) {
                JsonObject ranks = json.getAsJsonObject("ranks");
                for (Map.Entry<String, JsonElement> entry : ranks.entrySet()) {
                    JsonObject rankObj = entry.getValue().getAsJsonObject();
                    int gemsPerHour = rankObj.has("gemsPerHour")
                            ? rankObj.get("gemsPerHour").getAsInt() : defaultGemsPerHour;
                    rankGemsPerHour.put(entry.getKey().toLowerCase(), gemsPerHour);
                }
            }

            System.out.println("[AuctionHouse] Loaded " + rankGemsPerHour.size() + " ranks. Default gems/hr: " + defaultGemsPerHour);
        } catch (Exception e) {
            System.err.println("[AuctionHouse] Error loading ranks.json: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createDefaultRankConfig(File file) {
        JsonObject json = new JsonObject();
        json.addProperty("defaultGemsPerHour", 1);

        JsonObject ranks = new JsonObject();

        JsonObject vip = new JsonObject();
        vip.addProperty("gemsPerHour", 2);
        ranks.add("vip", vip);

        JsonObject mvp = new JsonObject();
        mvp.addProperty("gemsPerHour", 4);
        ranks.add("mvp", mvp);

        json.add("ranks", ranks);

        try (Writer writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("[AuctionHouse] Error creating default ranks.json: " + e.getMessage());
        }
    }

    private void loadPlayerRanks() {
        File file = new File(configDir, "ranks_players.json");
        if (!file.exists()) {
            return;
        }

        try (Reader reader = new FileReader(file)) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            playerRanks.clear();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                try {
                    UUID uuid = UUID.fromString(entry.getKey());
                    String rank = entry.getValue().getAsString().toLowerCase();
                    playerRanks.put(uuid, rank);
                } catch (IllegalArgumentException e) {
                    System.err.println("[AuctionHouse] Invalid UUID in ranks_players.json: " + entry.getKey());
                }
            }
            System.out.println("[AuctionHouse] Loaded " + playerRanks.size() + " player rank assignments.");
        } catch (Exception e) {
            System.err.println("[AuctionHouse] Error loading ranks_players.json: " + e.getMessage());
        }
    }

    private void savePlayerRanks() {
        File file = new File(configDir, "ranks_players.json");
        JsonObject json = new JsonObject();
        for (Map.Entry<UUID, String> entry : playerRanks.entrySet()) {
            json.addProperty(entry.getKey().toString(), entry.getValue());
        }

        try (Writer writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("[AuctionHouse] Error saving ranks_players.json: " + e.getMessage());
        }
    }

    public int getGemsPerHour(UUID player) {
        String rank = playerRanks.get(player);
        if (rank != null && rankGemsPerHour.containsKey(rank)) {
            return rankGemsPerHour.get(rank);
        }
        return defaultGemsPerHour;
    }

    public String getPlayerRank(UUID player) {
        return playerRanks.getOrDefault(player, "default");
    }

    public boolean setPlayerRank(UUID player, String rankName) {
        String lower = rankName.toLowerCase();
        if (!rankGemsPerHour.containsKey(lower)) {
            return false;
        }
        playerRanks.put(player, lower);
        savePlayerRanks();
        return true;
    }

    public void removePlayerRank(UUID player) {
        playerRanks.remove(player);
        savePlayerRanks();
    }

    public Map<String, Integer> getAllRanks() {
        return Collections.unmodifiableMap(rankGemsPerHour);
    }

    public int getDefaultGemsPerHour() {
        return defaultGemsPerHour;
    }

    public void reloadConfig() {
        loadRankConfig();
        loadPlayerRanks();
    }
}
