package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractRecipeBookScreen.class)
public class AbstractRecipeBookScreenMixin {

    @Inject(method = "initButton", at = @At("HEAD"), cancellable = true)
    private void onInitButton(CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            String dim = client.level.dimension().identifier().toString();
            if (dim.equals("echoes_of_the_void:alpha_era")
                   ) {
                ci.cancel();
            }
        }
    }
}
