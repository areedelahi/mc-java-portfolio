package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.block.EchoesBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityType.class)
public class BlockEntityTypeMixin {

    @Inject(method = "isValid", at = @At("HEAD"), cancellable = true)
    public void onIsValid(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        BlockEntityType<?> self = (BlockEntityType<?>) (Object) this;
        if (self == net.minecraft.world.level.block.entity.BlockEntityTypes.FURNACE && state.getBlock() == EchoesBlocks.ALPHA_FURNACE) {
            cir.setReturnValue(true);
        } else if (self == net.minecraft.world.level.block.entity.BlockEntityTypes.DISPENSER && 
                   net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().equals("dispenser")) {
            cir.setReturnValue(true);
        }
    }
}
