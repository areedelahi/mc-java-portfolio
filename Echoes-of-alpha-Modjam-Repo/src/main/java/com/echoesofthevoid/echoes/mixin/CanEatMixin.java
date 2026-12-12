package com.echoesofthevoid.echoes.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class CanEatMixin {

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void echoes_canEatIfMissingHealth(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player)(Object) this;
        String dim = player.level().dimension().identifier().toString();

        if (dim.equals("echoes_of_the_void:alpha_era")) {
            if (canAlwaysEat) {
                cir.setReturnValue(true);
            } else {

                cir.setReturnValue(player.getHealth() < player.getMaxHealth());
            }
        }
    }
}
