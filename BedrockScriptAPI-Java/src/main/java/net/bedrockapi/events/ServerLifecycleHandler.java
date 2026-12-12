package net.bedrockapi.events;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.bedrockapi.BedrockScriptManager;
import net.bedrockapi.AddonLoader;
import net.bedrockapi.wrappers.BedrockWorldAfterEventsWrapper;
import net.bedrockapi.wrappers.BedrockSystemBeforeEventsWrapper;
import net.bedrockapi.wrappers.BedrockEntityHurtBeforeEventSignalWrapper;
import com.example.ExampleMod;

public class ServerLifecycleHandler {

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(ServerLifecycleHandler::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerLifecycleHandler::onServerStopping);
    }

    private static void onServerStarted(MinecraftServer server) {
        try {
            BedrockScriptManager.logVerbose("Server started. Initializing BedrockScriptManager engine...");
            BedrockScriptManager.SERVER_INSTANCE = server;
            ExampleMod.SCRIPT_MANAGER = new BedrockScriptManager();
            ExampleMod.SCRIPT_MANAGER.initializeEngine();
            new AddonLoader().loadAddons(ExampleMod.SCRIPT_MANAGER);
            BedrockScriptManager.logVerbose("Firing WORLD_LOAD and STARTUP events...");
            BedrockWorldAfterEventsWrapper.WORLD_LOAD.fire();
            BedrockSystemBeforeEventsWrapper.STARTUP.fire(server);

            for (net.minecraft.server.level.ServerPlayer p : server.getPlayerList().getPlayers()) {
                server.getCommands().sendCommands(p);
            }
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in ServerLifecycleHandler.onServerStarted: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void onServerStopping(MinecraftServer server) {
        try {
            BedrockSystemBeforeEventsWrapper.SHUTDOWN.fire();
            BedrockEntityHurtBeforeEventSignalWrapper.LISTENERS.clear();
            BedrockScriptManager.DYNAMIC_PROPERTIES.clear();
            BedrockScriptManager.SERVER_INSTANCE = null;
            ExampleMod.SCRIPT_MANAGER = null;
        } catch (Exception e) {
            System.err.println("[BedrockJS] ERROR in ServerLifecycleHandler.onServerStopping: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
