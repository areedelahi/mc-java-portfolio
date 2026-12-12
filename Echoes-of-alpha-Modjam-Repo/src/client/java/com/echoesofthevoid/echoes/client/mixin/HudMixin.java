package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Inject(method = "extractFood", at = @At("HEAD"), cancellable = true)
    private void echoes_hideFoodBar(GuiGraphicsExtractor extractor, Player player, int y, int x, CallbackInfo ci) {
        if (player != null && player.level() != null) {
            String dim = player.level().dimension().identifier().toString();
            if (dim.equals("echoes_of_the_void:alpha_era")) {
                ci.cancel();
            }
        }
    }
}
