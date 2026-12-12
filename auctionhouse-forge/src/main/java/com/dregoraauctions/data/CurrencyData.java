package com.dregoraauctions.data;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CurrencyData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_currency";

    private final Map<UUID, Long> coins = new HashMap<>();
    private final Map<UUID, Long> gems = new HashMap<>();

    public CurrencyData(String name) {
        super(name);
    }

    public CurrencyData() {
        this(DATA_NAME);
    }

    public long getCoins(UUID player) {
        return coins.getOrDefault(player, 0L);
    }

    public Map<UUID, Long> getAllCoins() {
        return new HashMap<>(coins);
    }

    public void setCoins(UUID player, long amount) {
        coins.put(player, Math.max(0, amount));
        markDirty();
    }

    public void addCoins(UUID player, long amount) {
        coins.put(player, getCoins(player) + amount);
        markDirty();
    }

    public boolean removeCoins(UUID player, long amount) {
        long current = getCoins(player);
        if (current < amount) {
            return false;
        }
        coins.put(player, current - amount);
        markDirty();
        return true;
    }

    public long getGems(UUID player) {
        return gems.getOrDefault(player, 0L);
    }

    public void setGems(UUID player, long amount) {
        gems.put(player, Math.max(0, amount));
        markDirty();
    }

    public void addGems(UUID player, long amount) {
        gems.put(player, getGems(player) + amount);
        markDirty();
    }

    public boolean removeGems(UUID player, long amount) {
        long current = getGems(player);
        if (current < amount) {
            return false;
        }
        gems.put(player, current - amount);
        markDirty();
        return true;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        coins.clear();
        gems.clear();

        if (nbt.hasKey("coins")) {
            NBTTagList coinList = nbt.getTagList("coins", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < coinList.tagCount(); i++) {
                NBTTagCompound entry = coinList.getCompoundTagAt(i);
                UUID uuid = UUID.fromString(entry.getString("uuid"));
                long amount = entry.getLong("amount");
                coins.put(uuid, amount);
            }
        }

        if (nbt.hasKey("gems")) {
            NBTTagList gemList = nbt.getTagList("gems", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < gemList.tagCount(); i++) {
                NBTTagCompound entry = gemList.getCompoundTagAt(i);
                UUID uuid = UUID.fromString(entry.getString("uuid"));
                long amount = entry.getLong("amount");
                gems.put(uuid, amount);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList coinList = new NBTTagList();
        for (Map.Entry<UUID, Long> entry : coins.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("uuid", entry.getKey().toString());
            tag.setLong("amount", entry.getValue());
            coinList.appendTag(tag);
        }
        nbt.setTag("coins", coinList);

        NBTTagList gemList = new NBTTagList();
        for (Map.Entry<UUID, Long> entry : gems.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("uuid", entry.getKey().toString());
            tag.setLong("amount", entry.getValue());
            gemList.appendTag(tag);
        }
        nbt.setTag("gems", gemList);

        return nbt;
    }

    public static CurrencyData get(World world) {
        MapStorage storage = world.getMapStorage();
        CurrencyData instance = (CurrencyData) storage.getOrLoadData(CurrencyData.class, DATA_NAME);
        if (instance == null) {
            instance = new CurrencyData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
