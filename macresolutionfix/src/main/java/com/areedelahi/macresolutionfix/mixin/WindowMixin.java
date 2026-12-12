package com.areedelahi.macresolutionfix.mixin;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public abstract class WindowMixin {

    @Shadow public abstract boolean isFullscreen();
    @Shadow private void setMode() {}
    @Shadow public abstract void changeFullscreenVideoMode();
    @Shadow public abstract void setPreferredFullscreenVideoMode(java.util.Optional<com.mojang.blaze3d.platform.VideoMode> optional);
    @Shadow private java.util.Optional<com.mojang.blaze3d.platform.VideoMode> preferredFullscreenVideoMode;
    @Shadow private long handle;
    @Shadow private boolean fullscreen;

    private static boolean isFixing = false;

    @Inject(method = "onFramebufferResize", at = @At("TAIL"))
    private void onMacFullscreenResizeFix(long handleParam, int newWidth, int newHeight, CallbackInfo ci) {
        if (!com.mojang.blaze3d.platform.MacosUtil.IS_MACOS) return;
        if (this.preferredFullscreenVideoMode == null || !this.preferredFullscreenVideoMode.isPresent()) return;

        com.mojang.blaze3d.platform.VideoMode preferred = this.preferredFullscreenVideoMode.get();
        
        // If the size is already correct, do nothing
        if (Math.abs(newWidth - preferred.getWidth()) <= 10 && Math.abs(newHeight - preferred.getHeight()) <= 10) return;

        long monitor = org.lwjgl.glfw.GLFW.glfwGetPrimaryMonitor();
        if (monitor != 0L) {
            org.lwjgl.glfw.GLFWVidMode vidMode = org.lwjgl.glfw.GLFW.glfwGetVideoMode(monitor);
            if (vidMode != null) {
                boolean isNativePhysical = (newWidth == vidMode.width() && newHeight == vidMode.height());
                boolean isNativeLogical = (newWidth == vidMode.width() * 2 && newHeight == vidMode.height() * 2);
                
                if (isNativePhysical || isNativeLogical) {
                    if (!this.fullscreen) return; // Only trigger if internally in fullscreen
                    
                    if (!isFixing) {
                        isFixing = true;
                        
                        new Thread(() -> {
                            try {
                                Thread.sleep(1500);
                            } catch (InterruptedException e) {}
                            
                            net.minecraft.client.Minecraft.getInstance().execute(() -> {
                                if (!this.fullscreen) {
                                    this.fullscreen = true;
                                }
                                
                                com.mojang.blaze3d.platform.VideoMode fakeMode = null;
                                org.lwjgl.glfw.GLFWVidMode.Buffer modes = org.lwjgl.glfw.GLFW.glfwGetVideoModes(monitor);
                                if (modes != null) {
                                    for (int i = 0; i < modes.capacity(); i++) {
                                        org.lwjgl.glfw.GLFWVidMode m = modes.get(i);
                                        if (m.width() != preferred.getWidth() || m.height() != preferred.getHeight()) {
                                            fakeMode = new com.mojang.blaze3d.platform.VideoMode(
                                                    m.width(), m.height(),
                                                    m.redBits(), m.greenBits(), m.blueBits(),
                                                    m.refreshRate()
                                            );
                                            break;
                                        }
                                    }
                                }
                                
                                if (fakeMode == null) {
                                    fakeMode = new com.mojang.blaze3d.platform.VideoMode(
                                            preferred.getWidth(), preferred.getHeight() - 1, 
                                            preferred.getRedBits(), preferred.getGreenBits(), preferred.getBlueBits(), 
                                            preferred.getRefreshRate());
                                }
                                        
                                this.setPreferredFullscreenVideoMode(java.util.Optional.of(fakeMode));
                                this.changeFullscreenVideoMode();
                                
                                new Thread(() -> {
                                    try { Thread.sleep(500); } catch (InterruptedException e) {}
                                    net.minecraft.client.Minecraft.getInstance().execute(() -> {
                                        this.setPreferredFullscreenVideoMode(java.util.Optional.of(preferred));
                                        this.changeFullscreenVideoMode();
                                        
                                        net.minecraft.client.Minecraft.getInstance().options.fullscreen().set(true);
                                        
                                        isFixing = false;
                                    });
                                }).start();
                            });
                        }).start();
                    }
                }
            }
        }
    }
}
