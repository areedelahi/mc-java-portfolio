package com.lifesteal.items;

import com.lifesteal.LifestealMod;
import com.lifesteal.config.LifestealConfig;
import com.lifesteal.data.LifestealData;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public class ModItems {

    public static final String HEART_CRYSTAL_KEY = "LifestealHeartCrystal";
    public static final String REVIVE_BEACON_KEY = "LifestealReviveBeacon";

    public static ItemStack createHeartCrystal(int count) {
        ItemStack stack = new ItemStack(Items.NETHER_STAR, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("§cHeart Crystal"));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putBoolean(HEART_CRYSTAL_KEY, true);
        });
        return stack;
    }

    public static ItemStack createReviveBeacon(int count) {
        ItemStack stack = new ItemStack(Items.BEACON, count);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("§dRevive Beacon"));
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putBoolean(REVIVE_BEACON_KEY, true);
        });
        return stack;
    }

    public static void register() {

        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (level.isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.pass(stack);
            }

            CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);

            if (customData.contains(HEART_CRYSTAL_KEY)) {
                int currentHearts = LifestealData.getHearts(serverPlayer);
                int maxHearts = LifestealConfig.getInstance().maxHearts;
                int crystalValue = LifestealConfig.getInstance().heartCrystalValue;

                if (currentHearts >= maxHearts) {
                    serverPlayer.sendSystemMessage(Component.literal("§cYou already have the maximum number of hearts!"));
                    return InteractionResultHolder.fail(stack);
                }

                int newHearts = Math.min(currentHearts + crystalValue, maxHearts);
                LifestealData.setHearts(serverPlayer, newHearts);
                LifestealMod.applyHealthModifier(serverPlayer, newHearts);

                serverPlayer.sendSystemMessage(
                    Component.literal("§a♥ Used Heart Crystal! You now have §b" + newHearts + "§a hearts.")
                );

                if (!player.isCreative()) {
                    stack.shrink(1);
                }
                return InteractionResultHolder.success(stack);
            }

            if (customData.contains(REVIVE_BEACON_KEY)) {
                if (!LifestealConfig.getInstance().reviveBeaconEnabled) {
                    serverPlayer.sendSystemMessage(Component.literal("§cRevive Beacons are disabled on this server."));
                    return InteractionResultHolder.fail(stack);
                }

                if (stack.has(DataComponents.CUSTOM_NAME)) {
                    String targetName = stack.getHoverName().getString();
                    targetName = net.minecraft.ChatFormatting.stripFormatting(targetName);

                    var server = serverPlayer.getServer();
                    if (server == null) return InteractionResultHolder.fail(stack);

                    var banList = server.getPlayerList().getBans();
                    var profileOpt = server.getProfileCache().get(targetName);

                    if (profileOpt.isPresent()) {
                        var gameProfile = profileOpt.get();
                        var entry = banList.get(gameProfile);
                        if (entry != null) {
                            banList.remove(gameProfile);

                            ServerPlayer onlineTarget = server.getPlayerList().getPlayerByName(targetName);
                            if (onlineTarget != null) {
                                LifestealData.setHearts(onlineTarget, LifestealConfig.getInstance().reviveStartingHearts);
                                LifestealMod.applyHealthModifier(onlineTarget, LifestealConfig.getInstance().reviveStartingHearts);
                            }

                            serverPlayer.sendSystemMessage(
                                Component.literal("§a✓ Revive Beacon activated! §b" + targetName + "§a has been revived with §b" +
                                    LifestealConfig.getInstance().reviveStartingHearts + "§a heart(s)!")
                            );

                            server.getPlayerList().broadcastSystemMessage(
                                Component.literal("§d§l✦ " + targetName + " §dhas been revived by §b" + player.getName().getString() + "§d!"),
                                false
                            );

                            if (!player.isCreative()) {
                                stack.shrink(1);
                            }
                            return InteractionResultHolder.success(stack);
                        } else {
                            serverPlayer.sendSystemMessage(Component.literal("§c" + targetName + " is not banned/eliminated."));
                        }
                    } else {
                        serverPlayer.sendSystemMessage(Component.literal("§cPlayer not found: " + targetName));
                    }
                } else {
                    serverPlayer.sendSystemMessage(Component.literal(
                        "§eRename this Revive Beacon on an anvil to the player's name you want to revive, then right-click!"
                    ));
                }

                return InteractionResultHolder.fail(stack);
            }

            return InteractionResultHolder.pass(stack);
        });

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            entries.accept(createHeartCrystal(1));
            entries.accept(createReviveBeacon(1));
        });

        LifestealMod.LOGGER.info("Registered server-side Lifesteal items");
    }
}
