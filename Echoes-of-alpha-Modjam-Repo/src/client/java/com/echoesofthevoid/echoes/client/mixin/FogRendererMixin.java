package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    public void onSetupFog(Camera camera, int viewDistance, DeltaTracker deltaTracker, float partialTicks, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        if (level != null) {
            String dim = level.dimension().identifier().toString();
            if (dim.equals("echoes_of_the_void:alpha_era")) {
                FogData fog = cir.getReturnValue();
                if (fog != null) {

                    fog.environmentalStart = 2.0F;
                    fog.environmentalEnd = 36.0F;
                    fog.renderDistanceStart = 2.0F;
                    fog.renderDistanceEnd = 36.0F;
                }
            }
        }
    }
}
