package com.echoesofthevoid.echoes.corruption;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

public class AlphaExitHandler {

    public static void releasePlayer(ServerPlayer player, AlphaProgressTracker tracker) {
        AlphaProgressTracker.PlayerData data = tracker.getOrCreate(player.getUUID());

        MinecraftServer server = player.level().getServer();
        if (server == null) return;

        ResourceKey<Level> alphaKey = ResourceKey.create(
            net.minecraft.core.registries.Registries.DIMENSION,
            net.minecraft.resources.Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_era")
        );
        ServerLevel alphaLevel = server.getLevel(alphaKey);
        if (alphaLevel != null) {
            alphaLevel.getEntitiesOfClass(
                com.echoesofthevoid.echoes.entity.HerobrineEntity.class,
                player.getBoundingBox().inflate(200),
                e -> true
            ).forEach(Entity::discard);
        }

        tracker.releasePlayer(player.getUUID());

        ServerLevel overworld = server.overworld();
        Vec3 exitPos;
        float yaw = data.overworldYaw;
        float pitch = data.overworldPitch;

        if (data.overworldY > 1.0D) {
            exitPos = new Vec3(data.overworldX, data.overworldY, data.overworldZ);
        } else {
            BlockPos spawn = overworld.getRespawnData().pos();
            exitPos = new Vec3(spawn.getX() + 0.5D, spawn.getY() + 1.0D, spawn.getZ() + 0.5D);
        }

        TeleportTransition transition = new TeleportTransition(
            overworld,
            exitPos,
            Vec3.ZERO,
            yaw,
            pitch,
            TeleportTransition.DO_NOTHING
        );
        player.teleport(transition);
    }
}
