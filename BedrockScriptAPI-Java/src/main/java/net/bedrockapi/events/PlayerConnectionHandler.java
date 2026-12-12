package net.bedrockapi.events;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.MinecraftServer;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.bedrockapi.wrappers.BedrockWorldAfterEventsWrapper;

public class PlayerConnectionHandler {

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register(PlayerConnectionHandler::onPlayerJoin);
        ServerPlayConnectionEvents.DISCONNECT.register(PlayerConnectionHandler::onPlayerDisconnect);
    }

    private static void onPlayerJoin(ServerGamePacketListenerImpl handler, PacketSender sender, MinecraftServer server) {
        try {
            net.bedrockapi.BedrockScriptManager.logVerbose("Player connected: " + handler.player.getScoreboardName() + ". Firing PLAYER_SPAWN event...");
            BedrockWorldAfterEventsWrapper.PLAYER_SPAWN.fire(handler.player);
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in PlayerConnectionHandler.onPlayerJoin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void onPlayerDisconnect(ServerGamePacketListenerImpl handler, MinecraftServer server) {
        try {
            net.bedrockapi.BedrockScriptManager.logVerbose("Player disconnected: " + handler.player.getScoreboardName() + ". Firing PLAYER_LEAVE event...");
            BedrockWorldAfterEventsWrapper.PLAYER_LEAVE.fire(handler.player);
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in PlayerConnectionHandler.onPlayerDisconnect: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
