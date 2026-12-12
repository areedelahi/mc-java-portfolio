package com.dregoraauctions.config;

import com.dregoraauctions.data.CurrencyData;
import com.google.gson.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.*;
import java.util.*;

public class ShopManager {

    public static final int PAGE_SIZE = 28;

    private final List<ShopItem> items = new ArrayList<>();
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
        loadShopConfig();
    }

    private void loadShopConfig() {
        File file = new File(configDir, "shop.json");
        if (!file.exists()) {
            createDefaultShopConfig(file);
        }

        try (Reader reader = new FileReader(file)) {
            JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
            items.clear();

            if (json.has("items")) {
                JsonArray itemArray = json.getAsJsonArray("items");
                for (int i = 0; i < itemArray.size(); i++) {
                    JsonObject itemObj = itemArray.get(i).getAsJsonObject();
                    ShopItem shopItem = parseShopItem(itemObj);
                    if (shopItem != null) {
                        items.add(shopItem);
                    }
                }
            }

            System.out.println("[AuctionHouse] Loaded " + items.size() + " shop items.");
        } catch (Exception e) {
            System.err.println("[AuctionHouse] Error loading shop.json: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private ShopItem parseShopItem(JsonObject obj) {
        try {
            String itemId = obj.get("id").getAsString();
            int meta = obj.has("meta") ? obj.get("meta").getAsInt() : 0;
            String nbtString = obj.has("nbt") ? obj.get("nbt").getAsString() : "";
            int price = obj.get("price").getAsInt();
            int stock = obj.has("stock") ? obj.get("stock").getAsInt() : -1;
            String description = obj.has("description") ? obj.get("description").getAsString() : "";
            int amount = obj.has("amount") ? obj.get("amount").getAsInt() : 1;

            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(itemId));
            if (item == null) {
                System.err.println("[AuctionHouse] Unknown item in shop.json: " + itemId);
                return null;
            }

            ItemStack stack = new ItemStack(item, amount, meta);

            if (!nbtString.isEmpty()) {
                try {
                    NBTTagCompound nbt = JsonToNBT.getTagFromJson(nbtString);
                    stack.setTagCompound(nbt);
                } catch (NBTException e) {
                    System.err.println("[AuctionHouse] Invalid NBT in shop.json for " + itemId + ": " + e.getMessage());
                }
            }

            return new ShopItem(itemId, stack, price, stock, description);
        } catch (Exception e) {
            System.err.println("[AuctionHouse] Error parsing shop item: " + e.getMessage());
            return null;
        }
    }

    private void createDefaultShopConfig(File file) {
        JsonObject json = new JsonObject();
        JsonArray itemArray = new JsonArray();

        JsonObject sword = new JsonObject();
        sword.addProperty("id", "minecraft:diamond_sword");
        sword.addProperty("meta", 0);
        sword.addProperty("nbt", "{ench:[{id:16,lvl:5}],display:{Name:\"Legendary Blade\"}}");
        sword.addProperty("price", 10);
        sword.addProperty("stock", -1);
        sword.addProperty("amount", 1);
        sword.addProperty("description", "A powerful diamond sword with Sharpness V");
        itemArray.add(sword);

        JsonObject gapple = new JsonObject();
        gapple.addProperty("id", "minecraft:golden_apple");
        gapple.addProperty("meta", 1);
        gapple.addProperty("nbt", "");
        gapple.addProperty("price", 50);
        gapple.addProperty("stock", -1);
        gapple.addProperty("amount", 1);
        gapple.addProperty("description", "Enchanted Golden Apple");
        itemArray.add(gapple);

        json.add("items", itemArray);

        try (Writer writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("[AuctionHouse] Error creating default shop.json: " + e.getMessage());
        }
    }

    private void saveShopConfig() {
        File file = new File(configDir, "shop.json");
        JsonObject json = new JsonObject();
        JsonArray itemArray = new JsonArray();

        for (ShopItem shopItem : items) {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", shopItem.getRegistryId());
            obj.addProperty("meta", shopItem.getItemStack().getMetadata());
            if (shopItem.getItemStack().hasTagCompound()) {
                obj.addProperty("nbt", shopItem.getItemStack().getTagCompound().toString());
            } else {
                obj.addProperty("nbt", "");
            }
            obj.addProperty("price", shopItem.getPrice());
            obj.addProperty("stock", shopItem.getStock());
            obj.addProperty("amount", shopItem.getItemStack().getCount());
            obj.addProperty("description", shopItem.getDescription());
            itemArray.add(obj);
        }

        json.add("items", itemArray);

        try (Writer writer = new FileWriter(file)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("[AuctionHouse] Error saving shop.json: " + e.getMessage());
        }
    }

    public void addShopItem(ItemStack stack, int price, String description) {
        String registryId = stack.getItem().getRegistryName().toString();
        ShopItem shopItem = new ShopItem(registryId, stack, price, -1, description);
        items.add(shopItem);
        saveShopConfig();
    }

    public List<ShopItem> getItems(int page) {
        int start = (page - 1) * PAGE_SIZE;
        if (start >= items.size()) {
            return Collections.emptyList();
        }
        int end = Math.min(start + PAGE_SIZE, items.size());
        return new ArrayList<>(items.subList(start, end));
    }

    public int getTotalPages() {
        return Math.max(1, (int) Math.ceil((double) items.size() / PAGE_SIZE));
    }

    public int getTotalItems() {
        return items.size();
    }

    public ShopItem getItem(int index) {
        if (index < 0 || index >= items.size()) {
            return null;
        }
        return items.get(index);
    }

    public String buyItem(EntityPlayerMP player, int shopIndex, CurrencyData currencyData) {
        ShopItem item = getItem(shopIndex);
        if (item == null) {
            return "Invalid shop item.";
        }

        if (item.getStock() == 0) {
            return "This item is out of stock.";
        }

        UUID uuid = player.getUniqueID();
        if (!currencyData.removeGems(uuid, item.getPrice())) {
            return "You don't have enough gems. Need: " + item.getPrice() + ", Have: " + currencyData.getGems(uuid);
        }

        ItemStack stack = item.getItemStack().copy();
        if (!player.inventory.addItemStackToInventory(stack)) {

            player.dropItem(stack, false);
        }

        if (item.getStock() > 0) {
            item.decrementStock();
        }

        return null;
    }

    public void reloadConfig() {
        loadShopConfig();
    }

    public static class ShopItem {
        private final String registryId;
        private final ItemStack itemStack;
        private final int price; 
        private int stock; 
        private final String description;

        public ShopItem(String registryId, ItemStack itemStack, int price, int stock, String description) {
            this.registryId = registryId;
            this.itemStack = itemStack;
            this.price = price;
            this.stock = stock;
            this.description = description;
        }

        public String getRegistryId() { return registryId; }
        public ItemStack getItemStack() { return itemStack.copy(); }
        public int getPrice() { return price; }
        public int getStock() { return stock; }
        public String getDescription() { return description; }

        public boolean isUnlimited() { return stock == -1; }

        public void decrementStock() {
            if (stock > 0) stock--;
        }

        public String getStockDisplay() {
            return stock == -1 ? "∞" : String.valueOf(stock);
        }
    }
}
