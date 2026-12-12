package com.dregoraauctions.data;

import com.dregoraauctions.config.RankManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import java.util.*;

public class PlaytimeData extends WorldSavedData {

    private static final String DATA_NAME = "auctionhouse_playtime";

    private static final long TICKS_PER_HOUR = 72000L;

    private final Map<UUID, Long> accumulatedTicks = new HashMap<>();

    private final Map<UUID, Long> totalPlaytimeMinutes = new HashMap<>();

    private final transient Map<UUID, Long> sessionStartTick = new HashMap<>();

    public PlaytimeData(String name) {
        super(name);
    }

    public PlaytimeData() {
        this(DATA_NAME);
    }

    public void onLogin(UUID player, long currentTick) {
        sessionStartTick.put(player, currentTick);
    }

    public void onLogout(UUID player, long currentTick) {
        Long startTick = sessionStartTick.remove(player);
        if (startTick != null) {
            long sessionTicks = currentTick - startTick;
            accumulatedTicks.put(player, accumulatedTicks.getOrDefault(player, 0L) + sessionTicks);

            long sessionMinutes = sessionTicks / (20 * 60); 
            totalPlaytimeMinutes.put(player,
                    totalPlaytimeMinutes.getOrDefault(player, 0L) + sessionMinutes);

            markDirty();
        }
    }

    public Map<UUID, Integer> processGemAwards(long currentTick, MinecraftServer server,
                                                RankManager rankManager, CurrencyData currencyData) {
        Map<UUID, Integer> awards = new HashMap<>();

        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUniqueID();

            Long startTick = sessionStartTick.get(uuid);
            if (startTick == null) continue;

            long sessionTicks = currentTick - startTick;
            long totalTicks = accumulatedTicks.getOrDefault(uuid, 0L) + sessionTicks;

            if (totalTicks >= TICKS_PER_HOUR) {

                long hours = totalTicks / TICKS_PER_HOUR;
                long remainderTicks = totalTicks % TICKS_PER_HOUR;

                int gemsPerHour = rankManager.getGemsPerHour(uuid);
                int totalGems = (int) (hours * gemsPerHour);

                currencyData.addGems(uuid, totalGems);

                accumulatedTicks.put(uuid, remainderTicks);

                sessionStartTick.put(uuid, currentTick);

                long minutesPlayed = (hours * 60);
                totalPlaytimeMinutes.put(uuid,
                        totalPlaytimeMinutes.getOrDefault(uuid, 0L) + minutesPlayed);

                awards.put(uuid, totalGems);
                markDirty();
            }
        }

        return awards;
    }

    public long getTotalPlaytimeMinutes(UUID player) {
        return totalPlaytimeMinutes.getOrDefault(player, 0L);
    }

    public String getFormattedPlaytime(UUID player) {
        long minutes = getTotalPlaytimeMinutes(player);
        long hours = minutes / 60;
        long days = hours / 24;
        hours = hours % 24;
        minutes = minutes % 60;

        if (days > 0) {
            return days + "d " + hours + "h " + minutes + "m";
        } else if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes + "m";
    }

    public int getMinutesUntilNextGem(UUID player, long currentTick) {
        long sessionTicks = 0;
        Long startTick = sessionStartTick.get(player);
        if (startTick != null) {
            sessionTicks = currentTick - startTick;
        }
        long totalTicks = accumulatedTicks.getOrDefault(player, 0L) + sessionTicks;
        long remainderTicks = totalTicks % TICKS_PER_HOUR;
        long ticksRemaining = TICKS_PER_HOUR - remainderTicks;

        return (int) (ticksRemaining / (20 * 60));
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        accumulatedTicks.clear();
        totalPlaytimeMinutes.clear();

        if (nbt.hasKey("accumulated")) {
            NBTTagList list = nbt.getTagList("accumulated", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                UUID uuid = UUID.fromString(entry.getString("uuid"));
                long ticks = entry.getLong("ticks");
                accumulatedTicks.put(uuid, ticks);
            }
        }

        if (nbt.hasKey("totalPlaytime")) {
            NBTTagList list = nbt.getTagList("totalPlaytime", Constants.NBT.TAG_COMPOUND);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound entry = list.getCompoundTagAt(i);
                UUID uuid = UUID.fromString(entry.getString("uuid"));
                long minutes = entry.getLong("minutes");
                totalPlaytimeMinutes.put(uuid, minutes);
            }
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
        NBTTagList accList = new NBTTagList();
        for (Map.Entry<UUID, Long> entry : accumulatedTicks.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("uuid", entry.getKey().toString());
            tag.setLong("ticks", entry.getValue());
            accList.appendTag(tag);
        }
        nbt.setTag("accumulated", accList);

        NBTTagList ptList = new NBTTagList();
        for (Map.Entry<UUID, Long> entry : totalPlaytimeMinutes.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("uuid", entry.getKey().toString());
            tag.setLong("minutes", entry.getValue());
            ptList.appendTag(tag);
        }
        nbt.setTag("totalPlaytime", ptList);

        return nbt;
    }

    public static PlaytimeData get(World world) {
        MapStorage storage = world.getMapStorage();
        PlaytimeData instance = (PlaytimeData) storage.getOrLoadData(PlaytimeData.class, DATA_NAME);
        if (instance == null) {
            instance = new PlaytimeData();
            storage.setData(DATA_NAME, instance);
        }
        return instance;
    }
}
