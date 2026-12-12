package com.dregoraauctions.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraftforge.common.DimensionManager;

import java.io.*;

public class AuctionConfig {

    private long auctionDurationHours = 87600; // 10 years — effectively infinite
    private int maxListingsPerPlayer = 10;
    private int auctionPageSize = 28;

    private long orderDurationHours = 87600; // 10 years — effectively infinite
    private int maxOrdersPerPlayer = 5;
    private int ordersPageSize = 28;
    private long minOrderPricePerItem = 1;
    private int minOrderQuantity = 1;
    private int maxOrderQuantity = 100000;

    private long minSellPrice = 1;
    private long maxSellPrice = 1000000000; 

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
        loadConfig();
    }

    private void loadConfig() {
        File file = new File(configDir, "settings.json");
        if (!file.exists()) {
            createDefaultConfig(file);
        }

        try (Reader reader = new FileReader(file)) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();

            if (json.has("auctionDurationHours")) auctionDurationHours = json.get("auctionDurationHours").getAsLong();
            if (json.has("maxListingsPerPlayer")) maxListingsPerPlayer = json.get("maxListingsPerPlayer").getAsInt();
            if (json.has("auctionPageSize")) auctionPageSize = json.get("auctionPageSize").getAsInt();

            if (json.has("orderDurationHours")) orderDurationHours = json.get("orderDurationHours").getAsLong();
            if (json.has("maxOrdersPerPlayer")) maxOrdersPerPlayer = json.get("maxOrdersPerPlayer").getAsInt();
            if (json.has("ordersPageSize")) ordersPageSize = json.get("ordersPageSize").getAsInt();
            if (json.has("minOrderPricePerItem")) minOrderPricePerItem = json.get("minOrderPricePerItem").getAsLong();
            if (json.has("minOrderQuantity")) minOrderQuantity = json.get("minOrderQuantity").getAsInt();
            if (json.has("maxOrderQuantity")) maxOrderQuantity = json.get("maxOrderQuantity").getAsInt();

            if (json.has("minSellPrice")) minSellPrice = json.get("minSellPrice").getAsLong();
            if (json.has("maxSellPrice")) maxSellPrice = json.get("maxSellPrice").getAsLong();

            System.out.println("[AuctionHouse] Loaded settings.json (auction=" + auctionDurationHours + "h, orders=" + orderDurationHours + "h)");
        } catch (Exception e) {
            System.err.println("[AuctionHouse] Error loading settings.json: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createDefaultConfig(File file) {
        JsonObject json = new JsonObject();

        json.addProperty("_comment_auction", "Auction House settings");
        json.addProperty("auctionDurationHours", auctionDurationHours);
        json.addProperty("maxListingsPerPlayer", maxListingsPerPlayer);
        json.addProperty("auctionPageSize", auctionPageSize);

        json.addProperty("_comment_orders", "Orders system settings");
        json.addProperty("orderDurationHours", orderDurationHours);
        json.addProperty("maxOrdersPerPlayer", maxOrdersPerPlayer);
        json.addProperty("ordersPageSize", ordersPageSize);
        json.addProperty("minOrderPricePerItem", minOrderPricePerItem);
        json.addProperty("minOrderQuantity", minOrderQuantity);
        json.addProperty("maxOrderQuantity", maxOrderQuantity);

        json.addProperty("_comment_sell", "Sell price limits");
        json.addProperty("minSellPrice", minSellPrice);
        json.addProperty("maxSellPrice", maxSellPrice);

        try (Writer writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("[AuctionHouse] Error creating default settings.json: " + e.getMessage());
        }
    }

    public long getAuctionDurationMs() { return auctionDurationHours * 60L * 60L * 1000L; }
    public long getAuctionDurationHours() { return auctionDurationHours; }
    public int getMaxListingsPerPlayer() { return maxListingsPerPlayer; }
    public int getAuctionPageSize() { return auctionPageSize; }

    public long getOrderDurationMs() { return orderDurationHours * 60L * 60L * 1000L; }
    public long getOrderDurationHours() { return orderDurationHours; }
    public int getMaxOrdersPerPlayer() { return maxOrdersPerPlayer; }
    public int getOrdersPageSize() { return ordersPageSize; }
    public long getMinOrderPricePerItem() { return minOrderPricePerItem; }
    public int getMinOrderQuantity() { return minOrderQuantity; }
    public int getMaxOrderQuantity() { return maxOrderQuantity; }

    public long getMinSellPrice() { return minSellPrice; }
    public long getMaxSellPrice() { return maxSellPrice; }

    public void reloadConfig() {
        loadConfig();
    }
}
