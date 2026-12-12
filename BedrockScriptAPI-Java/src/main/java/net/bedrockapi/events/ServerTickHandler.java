package net.bedrockapi.events;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import com.example.ExampleMod;

public class ServerTickHandler {

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ServerTickHandler::onEndServerTick);
    }

    private static void onEndServerTick(MinecraftServer server) {
        try {
            if (ExampleMod.SCRIPT_MANAGER != null) {
                ExampleMod.SCRIPT_MANAGER.tick();
            }
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in ServerTickHandler.onEndServerTick: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
