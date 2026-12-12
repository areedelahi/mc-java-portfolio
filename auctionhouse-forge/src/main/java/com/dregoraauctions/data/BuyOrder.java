package com.dregoraauctions.data;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.UUID;

public class BuyOrder {

    private UUID id;
    private UUID buyerUUID;
    private String buyerName;
    private String itemRegistryName;
    private int itemMeta;
    private NBTTagCompound itemNBT;
    private NBTTagCompound sampleItem;
    private int quantityNeeded;
    private int quantityFilled;
    private long pricePerItem;
    private long totalEscrowed;
    private long createdAt;
    private long expiresAt;
    /** If > 0, this is a relist order: items auto-post to AH at this sell price instead of going to collection. */
    private long relistPrice = 0;

    public BuyOrder() {}

    public BuyOrder(UUID buyerUUID, String buyerName, ItemStack sampleStack,
                    int quantityNeeded, long pricePerItem, long durationMs) {
        this.id = UUID.randomUUID();
        this.buyerUUID = buyerUUID;
        this.buyerName = buyerName;

        ResourceLocation regName = sampleStack.getItem().getRegistryName();
        this.itemRegistryName = regName != null ? regName.toString() : "minecraft:air";
        this.itemMeta = sampleStack.getMetadata();
        this.itemNBT = sampleStack.hasTagCompound() ? sampleStack.getTagCompound().copy() : null;

        ItemStack sample = sampleStack.copy();
        sample.setCount(1);
        this.sampleItem = sample.writeToNBT(new NBTTagCompound());

        this.quantityNeeded = quantityNeeded;
        this.quantityFilled = 0;
        this.pricePerItem = pricePerItem;
        this.totalEscrowed = (long) quantityNeeded * pricePerItem;
        this.createdAt = System.currentTimeMillis();
        this.expiresAt = System.currentTimeMillis() + durationMs;
    }

    public UUID getId() { return id; }
    public UUID getBuyerUUID() { return buyerUUID; }
    public String getBuyerName() { return buyerName; }
    public String getItemRegistryName() { return itemRegistryName; }
    public int getItemMeta() { return itemMeta; }
    public int getQuantityNeeded() { return quantityNeeded; }
    public int getQuantityFilled() { return quantityFilled; }
    public long getPricePerItem() { return pricePerItem; }
    public long getTotalEscrowed() { return totalEscrowed; }
    public void setTotalEscrowed(long amount) { this.totalEscrowed = amount; }
    public long getCreatedAt() { return createdAt; }
    public long getExpiresAt() { return expiresAt; }
    public long getRelistPrice() { return relistPrice; }
    public void setRelistPrice(long price) { this.relistPrice = price; }
    public boolean isRelist() { return relistPrice > 0; }

    public int getRemaining() {
        return quantityNeeded - quantityFilled;
    }

    public boolean isComplete() {
        return quantityFilled >= quantityNeeded;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }

    public ItemStack getSampleItemStack() {
        return new ItemStack(sampleItem);
    }

    public String getItemDisplayName() {
        ItemStack stack = getSampleItemStack();
        if (!stack.isEmpty()) {
            String name = stack.getDisplayName();
            if (name != null && !name.isEmpty() && !name.equalsIgnoreCase("Air")) {
                return name;
            }
        }

        return itemRegistryName != null ? itemRegistryName : "Unknown Item";
    }

    public String getProgress() {
        return String.format("%,d/%,d", quantityFilled, quantityNeeded);
    }

    public int getPercentComplete() {
        if (quantityNeeded == 0) return 100;
        return (int) ((long) quantityFilled * 100 / quantityNeeded);
    }

    public String getTimeRemaining() {
        long remaining = expiresAt - System.currentTimeMillis();
        if (remaining <= 0) return "Expired";

        long days = remaining / (1000 * 60 * 60 * 24);
        long hours = (remaining / (1000 * 60 * 60)) % 24;
        long minutes = (remaining / (1000 * 60)) % 60;

        if (days > 0) {
            return days + "d " + hours + "h";
        } else if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes + "m";
    }

    /** Relist orders now have escrow upfront, so they calculate identically. */
    public long getRemainingEscrow() {
        return (long) getRemaining() * pricePerItem;
    }

    public boolean matchesItem(ItemStack stack) {
        if (stack.isEmpty()) return false;

        ResourceLocation regName = stack.getItem().getRegistryName();
        if (regName == null) return false;

        if (!regName.toString().equals(itemRegistryName)) return false;
        if (stack.getMetadata() != itemMeta) return false;

        // If this order was placed with NBT data (e.g. a specific potion type,
        // enchanted book, or any NBT-tagged item), the incoming item must also
        // have matching NBT, otherwise Luck V and Luck I would be treated as the
        // same item, which is wrong.
        // XAT rings are specifically ignored for NBT matching to allow selling
        // them regardless of internal capability tags or modes.
        if (itemNBT != null && !regName.getResourceDomain().equals("xat")) {
            if (!stack.hasTagCompound()) return false;
            // Compare only the relevant keys that were stored when the order was created.
            // We iterate the stored keys so we ignore cosmetic/display differences.
            for (String key : itemNBT.getKeySet()) {
                if (key.equalsIgnoreCase("UUIDMost") || key.equalsIgnoreCase("UUIDLeast") ||
                    key.equalsIgnoreCase("UUID") || key.equalsIgnoreCase("baubleUUID") ||
                    key.equalsIgnoreCase("Quality") || key.equalsIgnoreCase("display")) {
                    continue; // Ignore volatile/unique tags and display properties
                }
                if (!itemNBT.getTag(key).equals(stack.getTagCompound().getTag(key))) {
                    return false;
                }
            }
        }

        return true;
    }

    public int addFilled(int amount) {
        int canFill = Math.min(amount, getRemaining());
        quantityFilled += canFill;
        return canFill;
    }

    public NBTTagCompound toNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("id", id.toString());
        nbt.setString("buyerUUID", buyerUUID.toString());
        nbt.setString("buyerName", buyerName);
        nbt.setString("itemRegistryName", itemRegistryName);
        nbt.setInteger("itemMeta", itemMeta);
        if (itemNBT != null) {
            nbt.setTag("itemNBT", itemNBT.copy());
        }
        nbt.setTag("sampleItem", sampleItem.copy());
        nbt.setInteger("quantityNeeded", quantityNeeded);
        nbt.setInteger("quantityFilled", quantityFilled);
        nbt.setLong("pricePerItem", pricePerItem);
        nbt.setLong("totalEscrowed", totalEscrowed);
        nbt.setLong("createdAt", createdAt);
        nbt.setLong("expiresAt", expiresAt);
        if (relistPrice > 0) nbt.setLong("relistPrice", relistPrice);
        return nbt;
    }

    public static BuyOrder fromNBT(NBTTagCompound nbt) {
        BuyOrder order = new BuyOrder();
        order.id = UUID.fromString(nbt.getString("id"));
        order.buyerUUID = UUID.fromString(nbt.getString("buyerUUID"));
        order.buyerName = nbt.getString("buyerName");
        order.itemRegistryName = nbt.getString("itemRegistryName");
        order.itemMeta = nbt.getInteger("itemMeta");
        if (nbt.hasKey("itemNBT")) {
            order.itemNBT = nbt.getCompoundTag("itemNBT");
        }
        order.sampleItem = nbt.getCompoundTag("sampleItem");
        order.quantityNeeded = nbt.getInteger("quantityNeeded");
        order.quantityFilled = nbt.getInteger("quantityFilled");
        order.pricePerItem = nbt.getLong("pricePerItem");
        order.totalEscrowed = nbt.getLong("totalEscrowed");
        order.createdAt = nbt.getLong("createdAt");
        order.expiresAt = nbt.getLong("expiresAt");
        if (nbt.hasKey("relistPrice")) order.relistPrice = nbt.getLong("relistPrice");
        return order;
    }
}
