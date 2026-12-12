package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.debug.DebugLogging;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Shadow protected abstract void setSharedFlag(int i, boolean bl);

    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void echoes_preventSprinting(boolean sprinting, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            String dim = player.level().dimension().toString();
            if (sprinting && (dim.contains("alpha_era"))) {
                DebugLogging.debug("Sprint input from {} blocked in {}.", player.getName().getString(), dim);
                setSharedFlag(3, false);
                ci.cancel();
            }
        }
    }
}
