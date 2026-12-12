package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {

    @Shadow private boolean ambientOcclusion;

    @Redirect(method = "tesselateBlock", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;ambientOcclusion:Z"))
    private boolean redirectAmbientOcclusion(ModelBlockRenderer instance) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            String dim = client.level.dimension().identifier().toString();
        }
        return this.ambientOcclusion;
    }
}
