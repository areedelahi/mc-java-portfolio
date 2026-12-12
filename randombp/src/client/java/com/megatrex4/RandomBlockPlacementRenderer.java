package com.megatrex4;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2fStack;

public class RandomBlockPlacementRenderer {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("randomblockplacement", "textures/gui/rblock.png");

    public static void renderTexture(GuiGraphicsExtractor guiGraphicsExtractor, int screenWidth, int screenHeight) {
        int textureWidth = 16;
        int textureHeight = 16;
        int x = (screenWidth / 2) - (textureWidth / 2);
        int y = (screenHeight / 2) - (textureHeight / 2);

        Matrix3x2fStack poseStack = guiGraphicsExtractor.pose();

        poseStack.pushMatrix();
        poseStack.translate(0, -15);

        guiGraphicsExtractor.blit(TEXTURE, x, y, textureWidth, textureHeight, 0, 0, textureWidth, textureHeight);

        poseStack.popMatrix();
    }
}
