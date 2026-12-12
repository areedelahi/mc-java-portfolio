package com.megatrex4;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

public class RandomBlockPlacementClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("randomblockplacement");
	private static boolean randomPlacementMode = false;
	private static final Random random = new Random();
	private boolean wasRightClicking = false;
	private static RandomBlockPlacementClient instance;

	@Override
	public void onInitializeClient() {
		instance = this;
		KeyBindings.registerKeyBindings();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null && client.gui.screen() == null) {
				boolean isRightClicking = client.options.keyUse.isDown();
				boolean isPlacingBlock = isRightClicking && !wasRightClicking;

				if (randomPlacementMode && isPlacingBlock) {
					// Handle block placement
					handleBlockPlacement(client.player);
					wasRightClicking = true;
				} else if (!isRightClicking) {
					wasRightClicking = false;
				}
			}
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("randomblockplacement", "random_block_placement"), (guiGraphicsExtractor, deltaTracker) -> {
			Minecraft client = Minecraft.getInstance();
			if (randomPlacementMode && client.player != null && client.gui.screen() == null) {
				int screenWidth = client.getWindow().getGuiScaledWidth();
				int screenHeight = client.getWindow().getGuiScaledHeight();
				RandomBlockPlacementRenderer.renderTexture(guiGraphicsExtractor, screenWidth, screenHeight);
			}
		});
	}

	public static void onRandomPlaceKeyPressed() {
		randomPlacementMode = !randomPlacementMode;
	}

	public void handleBlockPlacement(LocalPlayer player) {
		if (randomPlacementMode && player.getMainHandItem().getItem() instanceof BlockItem) {
			randomizeHotbarSlot(player);
		}
	}

	private static void randomizeHotbarSlot(LocalPlayer player) {
		int currentSlot = player.getInventory().getSelectedSlot();
		int blockCount = 0;

		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getItem(i).getItem() instanceof BlockItem) {
				blockCount++;
			}
		}

		if (blockCount <= 1) {
			return;
		}

		int randomSlot;
		do {
			randomSlot = random.nextInt(9);
		} while (randomSlot == currentSlot || !(player.getInventory().getItem(randomSlot).getItem() instanceof BlockItem));

		player.getInventory().setSelectedSlot(randomSlot);
	}

	public static RandomBlockPlacementClient getInstance() {
		return instance;
	}
}
