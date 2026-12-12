package com.echoesofthevoid.echoes.block;

import com.echoesofthevoid.echoes.corruption.AlphaProgressTracker;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class AlphaPortalBlock extends NetherPortalBlock {

    public static final MapCodec<AlphaPortalBlock> CODEC = simpleCodec(AlphaPortalBlock::new);

    private static final ResourceKey<Level> ALPHA_DIM = ResourceKey.create(
        Registries.DIMENSION,
        Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_era")
    );

    public AlphaPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<NetherPortalBlock> codec() {

        @SuppressWarnings("unchecked")
        MapCodec<NetherPortalBlock> cast = (MapCodec<NetherPortalBlock>) (MapCodec<?>) CODEC;
        return cast;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal((Portal) this, pos);
        }
    }

    @Override
    public @Nullable TeleportTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos portalEntryPos) {
        if (!(entity instanceof ServerPlayer player)) return null;

        if (level.dimension() != Level.OVERWORLD) return null;

        ServerLevel alphaLevel = level.getServer().getLevel(ALPHA_DIM);
        if (alphaLevel == null) return null;

        AlphaProgressTracker tracker = AlphaProgressTracker.getOrCreate(
            level.getServer().overworld().getDataStorage()
        );
        if (tracker.isTrapped(player.getUUID())) return null;

        tracker.trapPlayer(
            player,
            player.getX(), player.getY(), player.getZ(),
            player.getYRot(), player.getXRot(),
            level.getOverworldClockTime() / 24000L
        );

        BlockPos spawn = alphaLevel.getRespawnData().pos();
        return new TeleportTransition(
            alphaLevel,
            new Vec3(spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5),
            Vec3.ZERO,
            player.getYRot(),
            player.getXRot(),
            TeleportTransition.PLAY_PORTAL_SOUND
        );
    }
}
