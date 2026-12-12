package com.dregoraauctions.data;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.UUID;

public class AuctionListing {

    private UUID id;
    private UUID sellerUUID;
    private String sellerName;
    private NBTTagCompound serializedItem;
    private long price; 
    private long expiresAt; 

    public AuctionListing() {
    }

    public AuctionListing(UUID sellerUUID, String sellerName, ItemStack item, long price, long durationMillis) {
        this.id = UUID.randomUUID();
        this.sellerUUID = sellerUUID;
        this.sellerName = sellerName;
        this.serializedItem = item.writeToNBT(new NBTTagCompound());
        this.price = price;
        this.expiresAt = System.currentTimeMillis() + durationMillis;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSellerUUID() {
        return sellerUUID;
    }

    public String getSellerName() {
        return sellerName;
    }

    public ItemStack getItemStack() {
        return new ItemStack(serializedItem);
    }

    public String getSafeDisplayName() {
        ItemStack stack = getItemStack();
        if (!stack.isEmpty()) {
            String name = stack.getDisplayName();
            if (name != null && !name.isEmpty() && !name.equalsIgnoreCase("Air")) {
                return name;
            }
        }

        if (serializedItem.hasKey("id")) {
            return serializedItem.getString("id");
        }
        return "Unknown Item";
    }

    public NBTTagCompound getSerializedItem() {
        return serializedItem;
    }

    public long getPrice() {
        return price;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiresAt;
    }

    public String getTimeRemaining() {
        long remaining = expiresAt - System.currentTimeMillis();
        if (remaining <= 0) return "Expired";

        long hours = remaining / (1000 * 60 * 60);
        long minutes = (remaining / (1000 * 60)) % 60;

        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes + "m";
    }

    public NBTTagCompound toNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("id", id.toString());
        nbt.setString("sellerUUID", sellerUUID.toString());
        nbt.setString("sellerName", sellerName);
        nbt.setTag("item", serializedItem);
        nbt.setLong("price", price);
        nbt.setLong("expiresAt", expiresAt);
        return nbt;
    }

    public static AuctionListing fromNBT(NBTTagCompound nbt) {
        AuctionListing listing = new AuctionListing();
        listing.id = UUID.fromString(nbt.getString("id"));
        listing.sellerUUID = UUID.fromString(nbt.getString("sellerUUID"));
        listing.sellerName = nbt.getString("sellerName");
        listing.serializedItem = nbt.getCompoundTag("item");
        listing.price = nbt.getLong("price");
        listing.expiresAt = nbt.getLong("expiresAt");
        return listing;
    }
}
