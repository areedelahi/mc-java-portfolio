package com.areed.xbridge.fabric.mixin;

import com.areed.xbridge.fabric.XBridgeFabricServer;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLoginPacketListenerImpl.class)
public abstract class ServerLoginNetworkHandlerMixin {

    private ServerboundHelloPacket xbridge$capturedHelloPacket;

    @Inject(method = "handleHello", at = @At("HEAD"))
    private void capturePacket(ServerboundHelloPacket packet, CallbackInfo ci) {
        this.xbridge$capturedHelloPacket = packet;
    }

    @Redirect(method = "handleHello", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;usesAuthentication()Z"))
    private boolean redirectUsesAuthentication(MinecraftServer server) {
        if (this.xbridge$capturedHelloPacket != null && this.xbridge$capturedHelloPacket.name() != null) {
            String username = this.xbridge$capturedHelloPacket.name();
            if (XBridgeFabricServer.getInstance().getXBridgeConfig().getBypassedUsernames().contains(username)) {
                return false; // Force offline mode for this specific bypassed user
            }
        }
        return server.usesAuthentication();
    }
}
