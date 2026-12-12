package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeBookComponent.class)
public class RecipeBookComponentMixin {

    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    public void onIsVisible(CallbackInfoReturnable<Boolean> cir) {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null) {
            String dim = client.level.dimension().identifier().toString();
            if (dim.equals("echoes_of_the_void:alpha_era")
                   ) {
                cir.setReturnValue(false);
            }
        }
    }
}
