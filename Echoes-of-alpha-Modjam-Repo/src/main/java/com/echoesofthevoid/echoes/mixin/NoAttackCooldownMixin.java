package com.echoesofthevoid.echoes.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class NoAttackCooldownMixin {

    @Inject(method = "getAttackStrengthScale", at = @At("HEAD"), cancellable = true)
    private void echoes_noAttackCooldown(float baseTime, CallbackInfoReturnable<Float> cir) {
        Player self = (Player)(Object) this;
        String dim = self.level().dimension().identifier().toString();
        if (dim.equals("echoes_of_the_void:alpha_era")) {
            cir.setReturnValue(1.0F);
        }
    }
}
