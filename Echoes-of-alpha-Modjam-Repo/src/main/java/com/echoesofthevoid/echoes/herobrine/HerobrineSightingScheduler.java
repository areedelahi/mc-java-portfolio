package com.echoesofthevoid.echoes.herobrine;

import com.echoesofthevoid.echoes.entity.HerobrineEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class HerobrineSightingScheduler {
    private static final ResourceKey<Level> ALPHA_DIMENSION = ResourceKey.create(
        net.minecraft.core.registries.Registries.DIMENSION,
        Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_era")
    );
    private static final float FOG_END = 36.0F;
    private static final long CHECK_INTERVAL = 100L;
    private static final long SIGHTING_COOLDOWN = 3600L;
    private static final Map<UUID, Long> NEXT_SIGHTING_TICKS = new ConcurrentHashMap<>();
    private static int tickCounter;

    private HerobrineSightingScheduler() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(HerobrineSightingScheduler::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        if (++tickCounter % CHECK_INTERVAL != 0) return;

        ServerLevel alphaLevel = server.getLevel(ALPHA_DIMENSION);
        if (alphaLevel == null) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level() != alphaLevel) continue;

            long now = alphaLevel.getGameTime();
            long next = NEXT_SIGHTING_TICKS.getOrDefault(player.getUUID(), 0L);
            if (now < next) continue;

            if (player.getRandom().nextFloat() < 0.03F) {
                NEXT_SIGHTING_TICKS.put(player.getUUID(), now + SIGHTING_COOLDOWN);
                HerobrineEntity.spawnAtFogEdge(player, alphaLevel, FOG_END);
            }
        }
    }

    public static boolean trigger(ServerPlayer player) {
        if (player.level().dimension() != ALPHA_DIMENSION) return false;
        HerobrineEntity.spawnAtFogEdge(player, (ServerLevel) player.level(), FOG_END);
        return true;
    }
}