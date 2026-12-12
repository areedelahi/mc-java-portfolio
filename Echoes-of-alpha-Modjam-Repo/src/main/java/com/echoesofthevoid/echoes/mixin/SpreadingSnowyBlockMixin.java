package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.block.EchoesBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SpreadingSnowyBlock.class)
public class SpreadingSnowyBlockMixin {

    @Redirect(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 0))
    private boolean redirectDecay(ServerLevel instance, BlockPos pos, BlockState state) {
        BlockState currentState = instance.getBlockState(pos);
        if (currentState.is(EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.GRASS_BLOCK))) {
            return instance.setBlockAndUpdate(pos, EchoesBlocks.ALPHA_BLOCK_MAP.get(Blocks.DIRT).defaultBlockState());
        }
        return instance.setBlockAndUpdate(pos, state);
    }
}
