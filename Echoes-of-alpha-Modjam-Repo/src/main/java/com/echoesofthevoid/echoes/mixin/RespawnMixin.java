package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.corruption.AlphaProgressTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.server.players.PlayerList.class)
public abstract class RespawnMixin {

    @Inject(method = "respawn", at = @At("RETURN"))
    private void echoes_forceAlphaRespawn(ServerPlayer oldPlayer, boolean keepEverything, Entity.RemovalReason reason,
                                           CallbackInfoReturnable<ServerPlayer> cir) {
        ServerPlayer newPlayer = cir.getReturnValue();
        if (newPlayer == null) return;

        MinecraftServer server = newPlayer.level().getServer();
        if (server == null) return;

        AlphaProgressTracker tracker = AlphaProgressTracker.getOrCreate(
            server.overworld().getDataStorage()
        );
        if (!tracker.isTrapped(newPlayer.getUUID())) return;

        ResourceKey<Level> alphaKey = ResourceKey.create(
            net.minecraft.core.registries.Registries.DIMENSION,
            net.minecraft.resources.Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_era")
        );
        ServerLevel alphaLevel = server.getLevel(alphaKey);
        if (alphaLevel == null) return;

        if (newPlayer.level().dimension() != alphaKey) {
            BlockPos spawn = alphaLevel.getRespawnData().pos();
            TeleportTransition transition = new TeleportTransition(
                alphaLevel,
                new Vec3(spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5),
                Vec3.ZERO,
                newPlayer.getYRot(),
                newPlayer.getXRot(),
                TeleportTransition.DO_NOTHING
            );
            newPlayer.teleport(transition);
        }
    }
}
