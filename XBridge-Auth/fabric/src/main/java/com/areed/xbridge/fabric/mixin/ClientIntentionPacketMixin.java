package com.areed.xbridge.fabric.mixin;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Connection.class)
public class ClientIntentionPacketMixin {

    @ModifyVariable(
            method = "sendPacket(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Packet<?> modifyHandshake(Packet<?> packet) {
        if (packet instanceof ClientIntentionPacket handshake) {
            String hostName = handshake.hostName();
            if (hostName != null && !hostName.contains("\0XBRIDGE\0")) {
                return new ClientIntentionPacket(
                        handshake.protocolVersion(),
                        hostName + "\0XBRIDGE\0",
                        handshake.port(),
                        handshake.intention()
                );
            }
        }
        return packet;
    }
}
