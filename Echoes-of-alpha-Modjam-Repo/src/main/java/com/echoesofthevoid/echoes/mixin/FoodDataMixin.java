package com.echoesofthevoid.echoes.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class FoodDataMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void echoes_disableRegen(net.minecraft.server.level.ServerPlayer player, CallbackInfo ci) {
        String dim = player.level().dimension().identifier().toString();
        if (dim.equals("echoes_of_the_void:alpha_era")) {

            ci.cancel();
        }
    }
}
