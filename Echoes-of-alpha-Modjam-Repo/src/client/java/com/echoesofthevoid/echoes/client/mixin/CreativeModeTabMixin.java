package com.echoesofthevoid.echoes.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {

    @Inject(method = "shouldDisplay", at = @At("HEAD"), cancellable = true)
    private void echoes_hideTabsByDimension(CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.level() == null) return;

        CreativeModeTab tab = (CreativeModeTab) (Object) this;
        Identifier tabId = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        if (tabId == null) return;

        boolean isAlphaTab = tabId.getNamespace().equals("echoes_of_the_void") && tabId.getPath().equals("alpha_era");

        if (tab.getType() == CreativeModeTab.Type.SEARCH || 
            tab.getType() == CreativeModeTab.Type.INVENTORY || 
            tab.getType() == CreativeModeTab.Type.HOTBAR) {
            return; 
        }

        String dimPath = mc.player.level().dimension().identifier().getPath();
        boolean inAlphaDimension = dimPath.equals("alpha_era");

        if (inAlphaDimension) {
            if (!isAlphaTab) cir.setReturnValue(false);
        } else {
            if (isAlphaTab) cir.setReturnValue(false);
        }
    }
}
