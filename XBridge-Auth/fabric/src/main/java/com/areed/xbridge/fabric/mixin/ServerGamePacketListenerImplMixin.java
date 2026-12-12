package com.areed.xbridge.fabric.mixin;

import com.areed.xbridge.fabric.XBridgeFabricServer;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Inject(method = "handleChatSessionUpdate", at = @At("HEAD"), cancellable = true)
    private void bypassProfileKeyValidation(ServerboundChatSessionUpdatePacket packet, CallbackInfo ci) {
        ServerGamePacketListenerImpl handler = (ServerGamePacketListenerImpl) (Object) this;
        String username = handler.player.getGameProfile().name();
        
        if (XBridgeFabricServer.getInstance().getXBridgeConfig().getBypassedUsernames().contains(username)) {
            // Completely ignore the chat session update (which contains the Profile Public Key) for bypassed offline players
            // This prevents the server from attempting to cryptographically validate the key and crashing the connection
            ci.cancel();
        }
    }
}
