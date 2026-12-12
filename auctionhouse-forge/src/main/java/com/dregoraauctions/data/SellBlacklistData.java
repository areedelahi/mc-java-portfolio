package com.dregoraauctions.data;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import java.util.*;

public class SellBlacklistData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_sell_blacklist";

    // Per-player set of blacklisted item keys
    private final Map<UUID, Set<String>> blacklists = new HashMap<>();

    public SellBlacklistData(String name) { super(name); }
    public SellBlacklistData() { this(DATA_NAME); }

    /**
     * Generates a unique key for an ItemStack that includes registry name,
     * metadata, and a hash of its NBT compound. This means Luck V and Luck I
     * are stored as separate blacklist entries.
     */
    public static String getItemKey(ItemStack stack) {
        if (stack.isEmpty()) return "air:0:0";
        net.minecraft.util.ResourceLocation rn = stack.getItem().getRegistryName();
        String reg = rn != null ? rn.toString() : "unknown";
        int meta = stack.getMetadata();
        int nbtHash = stack.hasTagCompound() ? stack.getTagCompound().toString().hashCode() : 0;
        return reg + ":" + meta + ":" + nbtHash;
    }

    public void addToBlacklist(UUID player, ItemStack item) {
        blacklists.computeIfAbsent(player, k -> new HashSet<>()).add(getItemKey(item));
        markDirty();
    }

    public void removeFromBlacklist(UUID player, ItemStack item) {
        Set<String> bl = blacklists.get(player);
        if (bl != null) {
            bl.remove(getItemKey(item));
            if (bl.isEmpty()) blacklists.remove(player);
            markDirty();
        }
    }

    public boolean isBlacklisted(UUID player, ItemStack item) {
        Set<String> bl = blacklists.get(player);
        return bl != null && bl.contains(getItemKey(item));
    }

    public Set<String> getBlacklist(UUID player) {
        return Collections.unmodifiableSet(blacklists.getOrDefault(player, Collections.emptySet()));
    }

    public void clearBlacklist(UUID player) {
        blacklists.remove(player);
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        blacklists.clear();
        if (!nbt.hasKey("blacklists")) return;
        NBTTagCompound tag = nbt.getCompoundTag("blacklists");
        for (String key : tag.getKeySet()) {
            try {
                UUID uuid = UUID.fromString(key);
                NBTTagList list = tag.getTagList(key, Constants.NBT.TAG_STRING);
                Set<String> items = new HashSet<>();
                for (int i = 0; i < list.tagCount(); i++) items.add(list.getStringTagAt(i));
                if (!items.isEmpty()) blacklists.put(uuid, items);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagCompound tag = new NBTTagCompound();
        for (Map.Entry<UUID, Set<String>> entry : blacklists.entrySet()) {
            NBTTagList list = new NBTTagList();
            for (String item : entry.getValue()) list.appendTag(new NBTTagString(item));
            tag.setTag(entry.getKey().toString(), list);
        }
        nbt.setTag("blacklists", tag);
        return nbt;
    }

    public static SellBlacklistData get(World world) {
        MapStorage storage = world.getMapStorage();
        SellBlacklistData instance = (SellBlacklistData) storage.getOrLoadData(SellBlacklistData.class, DATA_NAME);
        if (instance == null) {
            instance = new SellBlacklistData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
