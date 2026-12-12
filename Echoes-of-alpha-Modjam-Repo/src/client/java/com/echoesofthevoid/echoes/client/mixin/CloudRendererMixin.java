package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CloudRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(CloudRenderer.class)
public class CloudRendererMixin {

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private CloudStatus modifyCloudStatus(CloudStatus original) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            String dim = client.level.dimension().identifier().toString();
        }
        return original;
    }
}
