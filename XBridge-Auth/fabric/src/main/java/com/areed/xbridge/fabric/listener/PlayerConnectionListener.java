package com.areed.xbridge.fabric.listener;

import com.areed.xbridge.identity.XBridgeIdentity;
import com.areed.xbridge.identity.XuidUtils;
import com.areed.xbridge.fabric.XBridgeFabricMod;
import com.areed.xbridge.fabric.XBridgeFabricServer;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import java.util.Map;
import java.util.UUID;

public class PlayerConnectionListener implements ServerPlayConnectionEvents.Join, ServerPlayConnectionEvents.Disconnect {

    private final XBridgeFabricServer server;
    private final Map<UUID, XBridgeIdentity> verifiedPlayers;

    public PlayerConnectionListener(XBridgeFabricServer server, Map<UUID, XBridgeIdentity> verifiedPlayers) {
        this.server = server;
        this.verifiedPlayers = verifiedPlayers;
    }

    @Override
    public void onPlayReady(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer minecraftServer) {
        UUID uuid = handler.player.getUUID();

        if (XuidUtils.isFloodgateUuid(uuid) && !verifiedPlayers.containsKey(uuid)) {
            if (server.getXBridgeConfig().isDebugLogging()) {
                XBridgeFabricMod.LOGGER.info("[XBridge] Detected Geyser/Floodgate player: "
                        + handler.player.getName().getString() + " (skipping XBridge processing)");
            }
            return;
        }

        XBridgeIdentity identity = verifiedPlayers.get(uuid);
        if (identity != null) {
            XBridgeFabricMod.LOGGER.info("[XBridge] XBridge player joined: "
                    + identity.prefixedName()
                    + " (XUID: " + identity.xuid()
                    + ", UUID: " + uuid + ")");
        }
    }

    @Override
    public void onPlayDisconnect(ServerGamePacketListenerImpl handler, MinecraftServer minecraftServer) {
        UUID uuid = handler.player.getUUID();
        XBridgeIdentity removed = verifiedPlayers.remove(uuid);

        if (removed != null && server.getXBridgeConfig().isDebugLogging()) {
            XBridgeFabricMod.LOGGER.info("[XBridge] XBridge player disconnected: "
                    + removed.prefixedName());
        }
    }
}
