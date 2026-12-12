package com.echoesofthevoid.echoes.corruption;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

import java.util.*;

public class AlphaProgressTracker extends SavedData {

    public static final String ALPHA_DIM_KEY = "echoes_of_the_void:alpha_era";

    public static class PlayerData {
        public double overworldX, overworldY, overworldZ;
        public float overworldYaw, overworldPitch;
        public long entryGameDay;
        public boolean isTrapped;
        public Set<Long> daysWithPlea = new HashSet<>();

        public boolean hasMetEscapeCondition() {
            return daysWithPlea.size() >= 10;
        }

        public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.DOUBLE.fieldOf("ox").forGetter(d -> d.overworldX),
            Codec.DOUBLE.fieldOf("oy").forGetter(d -> d.overworldY),
            Codec.DOUBLE.fieldOf("oz").forGetter(d -> d.overworldZ),
            Codec.FLOAT.fieldOf("oyaw").forGetter(d -> d.overworldYaw),
            Codec.FLOAT.fieldOf("opitch").forGetter(d -> d.overworldPitch),
            Codec.LONG.fieldOf("entryDay").forGetter(d -> d.entryGameDay),
            Codec.BOOL.fieldOf("trapped").forGetter(d -> d.isTrapped),
            Codec.LONG.listOf().fieldOf("pleas").forGetter(d -> new ArrayList<>(d.daysWithPlea))
        ).apply(inst, (ox, oy, oz, oyaw, opitch, entry, trapped, pleas) -> {
            PlayerData d = new PlayerData();
            d.overworldX = ox; d.overworldY = oy; d.overworldZ = oz;
            d.overworldYaw = oyaw; d.overworldPitch = opitch;
            d.entryGameDay = entry; d.isTrapped = trapped;
            d.daysWithPlea = new HashSet<>(pleas);
            return d;
        }));
    }

    private final Map<UUID, PlayerData> players;

    private static final Codec<Map<UUID, PlayerData>> PLAYERS_CODEC =
        Codec.unboundedMap(
            Codec.STRING.xmap(UUID::fromString, UUID::toString),
            PlayerData.CODEC
        );

    public static final Codec<AlphaProgressTracker> FULL_CODEC =
        PLAYERS_CODEC.xmap(AlphaProgressTracker::new, t -> t.players);

    public static final SavedDataType<AlphaProgressTracker> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_progress"),
        () -> new AlphaProgressTracker(new HashMap<>()),
        FULL_CODEC,
        DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES
    );

    private AlphaProgressTracker(Map<UUID, PlayerData> players) {
        this.players = new HashMap<>(players);
    }

    public static AlphaProgressTracker getOrCreate(SavedDataStorage storage) {
        return storage.computeIfAbsent(TYPE);
    }

    public PlayerData getOrCreate(UUID uuid) {
        return players.computeIfAbsent(uuid, k -> new PlayerData());
    }

    public boolean isTrapped(UUID uuid) {
        PlayerData d = players.get(uuid);
        return d != null && d.isTrapped;
    }

    public void recordPlea(UUID uuid, long currentGameDay) {
        getOrCreate(uuid).daysWithPlea.add(currentGameDay);
        setDirty();
    }

    public void trapPlayer(ServerPlayer player, double owX, double owY, double owZ,
                            float yaw, float pitch, long gameDay) {
        PlayerData d = getOrCreate(player.getUUID());
        d.overworldX = owX; d.overworldY = owY; d.overworldZ = owZ;
        d.overworldYaw = yaw; d.overworldPitch = pitch;
        d.entryGameDay = gameDay;
        d.isTrapped = true;
        d.daysWithPlea.clear();
        setDirty();
    }

    public void releasePlayer(UUID uuid) {
        PlayerData d = players.get(uuid);
        if (d != null) { d.isTrapped = false; setDirty(); }
    }

    public Map<UUID, PlayerData> getAllPlayers() {
        return Collections.unmodifiableMap(players);
    }
}
