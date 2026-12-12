package com.megatrex4;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static KeyMapping randomPlaceKey;

    public static void registerKeyBindings() {
        randomPlaceKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.randomblockplacement.toggle", // Updated to match usage
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (randomPlaceKey.consumeClick()) {
                RandomBlockPlacementClient.onRandomPlaceKeyPressed();
            }
        });
    }
}
