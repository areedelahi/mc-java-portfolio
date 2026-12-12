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

public class CombatData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_combat";

    private final Map<UUID, Integer> kills = new HashMap<>();
    private final Map<UUID, Integer> deaths = new HashMap<>();

    public CombatData(String name) {
        super(name);
    }

    public CombatData() {
        this(DATA_NAME);
    }

    public int getKills(UUID player) {
        return kills.getOrDefault(player, 0);
    }

    public void addKill(UUID player) {
        kills.put(player, getKills(player) + 1);
        markDirty();
    }

    public int getDeaths(UUID player) {
        return deaths.getOrDefault(player, 0);
    }

    public void addDeath(UUID player) {
        deaths.put(player, getDeaths(player) + 1);
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        kills.clear();
        deaths.clear();

        if (nbt.hasKey("kills")) {
            NBTTagList list = nbt.getTagList("kills", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                UUID uuid = UUID.fromString(entry.getString("uuid"));
                int amount = entry.getInteger("amount");
                kills.put(uuid, amount);
            }
        }

        if (nbt.hasKey("deaths")) {
            NBTTagList list = nbt.getTagList("deaths", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                UUID uuid = UUID.fromString(entry.getString("uuid"));
                int amount = entry.getInteger("amount");
                deaths.put(uuid, amount);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagList killList = new NBTTagList();
        for (Map.Entry<UUID, Integer> entry : kills.entrySet()) {
            NBTTagCompound nbtEntry = new NBTTagCompound();
            nbtEntry.setString("uuid", entry.getKey().toString());
            nbtEntry.setInteger("amount", entry.getValue());
            killList.appendTag(nbtEntry);
        }
        compound.setTag("kills", killList);

        NBTTagList deathList = new NBTTagList();
        for (Map.Entry<UUID, Integer> entry : deaths.entrySet()) {
            NBTTagCompound nbtEntry = new NBTTagCompound();
            nbtEntry.setString("uuid", entry.getKey().toString());
            nbtEntry.setInteger("amount", entry.getValue());
            deathList.appendTag(nbtEntry);
        }
        compound.setTag("deaths", deathList);

        return compound;
    }

    public static CombatData get(World world) {
        if (world == null) {
            System.err.println("[DEBUG-DREGORA] Error: World is null in CombatData.get()");
            return new CombatData();
        }

        MapStorage storage = world.getMapStorage();
        if (storage == null) {
            System.err.println("[DEBUG-DREGORA] Error: MapStorage is null in CombatData.get()");
            return new CombatData();
        }

        CombatData instance = (CombatData) storage.getOrLoadData(CombatData.class, DATA_NAME);
        if (instance == null) {
            instance = new CombatData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
