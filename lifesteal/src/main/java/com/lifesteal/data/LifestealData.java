package com.lifesteal.data;

import com.lifesteal.LifestealMod;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class LifestealData {

    public static final AttachmentType<Integer> HEARTS = AttachmentRegistry.<Integer>builder()
        .persistent(Codec.INT)
        .initializer(() -> 0) 
        .buildAndRegister(ResourceLocation.fromNamespaceAndPath(LifestealMod.MOD_ID, "hearts"));

    public static int getHearts(ServerPlayer player) {
        return player.getAttachedOrCreate(HEARTS);
    }

    public static void setHearts(ServerPlayer player, int hearts) {
        player.setAttached(HEARTS, hearts);
    }

    public static void copyData(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        int hearts = oldPlayer.getAttachedOrCreate(HEARTS);
        newPlayer.setAttached(HEARTS, hearts);
    }
}
