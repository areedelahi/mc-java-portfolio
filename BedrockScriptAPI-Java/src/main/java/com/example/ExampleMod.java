package com.example;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.bedrockapi.events.ServerLifecycleHandler;
import net.bedrockapi.events.ServerTickHandler;
import net.bedrockapi.events.EntityEventHandler;
import net.bedrockapi.events.PlayerConnectionHandler;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "modid";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static net.bedrockapi.BedrockScriptManager SCRIPT_MANAGER;

	@Override
	public void onInitialize() {
		ServerLifecycleHandler.register();
		ServerTickHandler.register();
		EntityEventHandler.register();
		PlayerConnectionHandler.register();

		LOGGER.info("BedrockAPI loaded and event handlers initialized.");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
