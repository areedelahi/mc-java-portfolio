package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {

    @ModifyVariable(method = "renderSunMoonAndStars", at = @At("HEAD"), argsOnly = true)
    private MoonPhase modifyMoonPhase(MoonPhase original) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            String dim = client.level.dimension().identifier().toString();
        }
        return original;
    }
}
