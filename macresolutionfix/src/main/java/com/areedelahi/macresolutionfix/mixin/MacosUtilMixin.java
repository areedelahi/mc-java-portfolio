package com.areedelahi.macresolutionfix.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(com.mojang.blaze3d.platform.MacosUtil.class)
public class MacosUtilMixin {
    @Inject(method = "exitNativeFullscreen", at = @At("HEAD"), cancellable = true)
    private static void onExitNativeFullscreen(com.mojang.blaze3d.platform.Window window, CallbackInfo ci) {
        ci.cancel(); // Prevent macOS from starting the shrink animation!
    }
}
