package com.dregoraauctions.data;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

import java.util.*;
import java.util.stream.Collectors;

public class CollectionsData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_collections";

    // itemKey (registryName:meta) -> playerUUID -> totalSold
    private final Map<String, Map<UUID, Long>> sales = new HashMap<>();
    // itemKey -> sample item NBT for GUI display
    private final Map<String, NBTTagCompound> sampleItems = new HashMap<>();
    // UUID -> last known player name for leaderboard display
    private final Map<UUID, String> playerNames = new HashMap<>();

    public CollectionsData(String name) { super(name); }
    public CollectionsData() { this(DATA_NAME); }

    /** Item key is registryName:meta — groups all NBT variants together for display purposes. */
    public static String getItemKey(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ResourceLocation rn = stack.getItem().getRegistryName();
        if (rn == null) return null;
        return rn.toString() + ":" + stack.getMetadata();
    }

    public void recordSale(UUID playerUUID, String playerName, ItemStack item, long quantity) {
        String key = getItemKey(item);
        if (key == null || quantity <= 0) return;
        sales.computeIfAbsent(key, k -> new HashMap<>()).merge(playerUUID, quantity, Long::sum);
        // Always keep the freshest sample for this item type
        ItemStack sample = item.copy();
        sample.setCount(1);
        sampleItems.put(key, sample.writeToNBT(new NBTTagCompound()));
        playerNames.put(playerUUID, playerName);
        markDirty();
    }

    public ItemStack getSampleItem(String itemKey) {
        NBTTagCompound nbt = sampleItems.get(itemKey);
        return nbt != null ? new ItemStack(nbt) : ItemStack.EMPTY;
    }

    public long getTotalVolume(String itemKey) {
        Map<UUID, Long> map = sales.get(itemKey);
        if (map == null) return 0;
        return map.values().stream().mapToLong(Long::longValue).sum();
    }

    /** Returns top {@code limit} item keys sorted by total volume descending. */
    public List<String> getTopItems(int limit, String searchQuery) {
        return sales.keySet().stream()
                .filter(key -> {
                    if (searchQuery == null || searchQuery.isEmpty()) return true;
                    ItemStack sample = getSampleItem(key);
                    String name = sample.isEmpty() ? key : sample.getDisplayName();
                    return name.toLowerCase().contains(searchQuery.toLowerCase()) || key.toLowerCase().contains(searchQuery.toLowerCase());
                })
                .sorted(Comparator.comparingLong(this::getTotalVolume).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Returns sorted leaderboard entries for a given item key, highest first. */
    public List<Map.Entry<UUID, Long>> getLeaderboard(String itemKey) {
        Map<UUID, Long> map = sales.getOrDefault(itemKey, Collections.emptyMap());
        return map.entrySet().stream()
                .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                .collect(Collectors.toList());
    }

    public String getPlayerName(UUID uuid) {
        return playerNames.getOrDefault(uuid, uuid.toString().substring(0, 8));
    }

    /** Returns 1-based rank of player for this item, or -1 if not on leaderboard. */
    public int getPlayerRank(String itemKey, UUID uuid) {
        List<Map.Entry<UUID, Long>> board = getLeaderboard(itemKey);
        for (int i = 0; i < board.size(); i++) {
            if (board.get(i).getKey().equals(uuid)) return i + 1;
        }
        return -1;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        sales.clear(); sampleItems.clear(); playerNames.clear();

        if (nbt.hasKey("sales")) {
            NBTTagCompound salesTag = nbt.getCompoundTag("sales");
            for (String itemKey : salesTag.getKeySet()) {
                NBTTagCompound playerTag = salesTag.getCompoundTag(itemKey);
                Map<UUID, Long> map = new HashMap<>();
                for (String uuidStr : playerTag.getKeySet()) {
                    try { map.put(UUID.fromString(uuidStr), playerTag.getLong(uuidStr)); }
                    catch (Exception ignored) {}
                }
                if (!map.isEmpty()) sales.put(itemKey, map);
            }
        }
        if (nbt.hasKey("samples")) {
            NBTTagCompound samplesTag = nbt.getCompoundTag("samples");
            for (String key : samplesTag.getKeySet())
                sampleItems.put(key, samplesTag.getCompoundTag(key));
        }
        if (nbt.hasKey("names")) {
            NBTTagCompound namesTag = nbt.getCompoundTag("names");
            for (String uuidStr : namesTag.getKeySet()) {
                try { playerNames.put(UUID.fromString(uuidStr), namesTag.getString(uuidStr)); }
                catch (Exception ignored) {}
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagCompound salesTag = new NBTTagCompound();
        for (Map.Entry<String, Map<UUID, Long>> entry : sales.entrySet()) {
            NBTTagCompound playerTag = new NBTTagCompound();
            for (Map.Entry<UUID, Long> pe : entry.getValue().entrySet())
                playerTag.setLong(pe.getKey().toString(), pe.getValue());
            salesTag.setTag(entry.getKey(), playerTag);
        }
        nbt.setTag("sales", salesTag);

        NBTTagCompound samplesTag = new NBTTagCompound();
        for (Map.Entry<String, NBTTagCompound> e : sampleItems.entrySet())
            samplesTag.setTag(e.getKey(), e.getValue());
        nbt.setTag("samples", samplesTag);

        NBTTagCompound namesTag = new NBTTagCompound();
        for (Map.Entry<UUID, String> e : playerNames.entrySet())
            namesTag.setString(e.getKey().toString(), e.getValue());
        nbt.setTag("names", namesTag);

        return nbt;
    }

    public static CollectionsData get(World world) {
        MapStorage storage = world.getMapStorage();
        CollectionsData instance = (CollectionsData) storage.getOrLoadData(CollectionsData.class, DATA_NAME);
        if (instance == null) {
            instance = new CollectionsData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
