package com.echoesofthevoid.echoes.block;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AlphaPortalActivator {

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide()) return InteractionResult.PASS;

            BlockPos pos = hitResult.getBlockPos();
            BlockState state = level.getBlockState(pos);
            ItemStack stack = player.getItemInHand(hand);

            if (state.is(Blocks.MOSSY_COBBLESTONE) && stack.is(Blocks.MOSS_BLOCK.asItem())) {
                if (trySpawnPortal(level, pos)) {

                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.PORTAL_TRIGGER, 
                        net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.PASS;
        });
    }

    private static boolean trySpawnPortal(Level level, BlockPos clickedPos) {

        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            for (int dy = -4; dy <= 0; dy++) {
                for (int dAxis = -3; dAxis <= 0; dAxis++) {
                    BlockPos corner = clickedPos.above(dy).relative(axis, dAxis);
                    if (checkAndFillFrame(level, corner, axis)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean checkAndFillFrame(Level level, BlockPos bottomLeft, Direction.Axis axis) {
        int width = 4;
        int height = 5;

        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                BlockPos p = bottomLeft.relative(axis, i).above(j);
                boolean isEdge = (i == 0 || i == width - 1 || j == 0 || j == height - 1);

                if (isEdge) {
                    if (!level.getBlockState(p).is(Blocks.MOSSY_COBBLESTONE)) {
                        return false;
                    }
                } else {
                    if (!level.getBlockState(p).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }

        BlockState portalState = EchoesBlocks.ALPHA_PORTAL.defaultBlockState()
            .setValue(NetherPortalBlock.AXIS, axis);
        for (int i = 1; i < width - 1; i++) {
            for (int j = 1; j < height - 1; j++) {
                BlockPos p = bottomLeft.relative(axis, i).above(j);
                level.setBlock(p, portalState, 3);
            }
        }

        return true;
    }
}
