package com.megatrex4.mixin.client;

import com.megatrex4.RandomBlockPlacementClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public class PlayerInteractBlockMixin {

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void onBlockPlaceSuccess(LocalPlayer player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        RandomBlockPlacementClient clientInstance = RandomBlockPlacementClient.getInstance();
        if (clientInstance != null) {
            clientInstance.handleBlockPlacement(Minecraft.getInstance().player);
        }
    }
}
