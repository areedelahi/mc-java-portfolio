package com.lifesteal;

import com.lifesteal.config.LifestealConfig;
import com.lifesteal.data.LifestealData;
import com.lifesteal.commands.LifestealCommands;
import com.lifesteal.items.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LifestealMod implements ModInitializer {
    public static final String MOD_ID = "lifesteal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceLocation HEALTH_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "lifesteal_health");

    @Override
    public void onInitialize() {
        LOGGER.info("Lifesteal Mod initializing...");

        LifestealConfig.load();

        ModItems.register();

        LifestealCommands.register();

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, killer, killed) -> {
            if (killer instanceof ServerPlayer attackerPlayer && killed instanceof ServerPlayer victimPlayer) {
                if (!LifestealConfig.getInstance().enabled) return;

                int attackerHearts = LifestealData.getHearts(attackerPlayer);
                int victimHearts = LifestealData.getHearts(victimPlayer);

                int heartsToSteal = LifestealConfig.getInstance().heartsPerKill;

                int newAttackerHearts = Math.min(attackerHearts + heartsToSteal, LifestealConfig.getInstance().maxHearts);
                LifestealData.setHearts(attackerPlayer, newAttackerHearts);
                applyHealthModifier(attackerPlayer, newAttackerHearts);

                attackerPlayer.sendSystemMessage(
                    Component.literal("§a♥ You stole " + heartsToSteal + " heart(s)! You now have " + newAttackerHearts + " hearts.")
                );

                int newVictimHearts = victimHearts - heartsToSteal;
                LifestealData.setHearts(victimPlayer, newVictimHearts);

                victimPlayer.sendSystemMessage(
                    Component.literal("§c♥ You lost " + heartsToSteal + " heart(s)! You now have " + Math.max(newVictimHearts, 0) + " hearts.")
                );

                if (newVictimHearts <= 0 && LifestealConfig.getInstance().banOnZeroHearts) {
                    banPlayer(victimPlayer);
                }
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!LifestealConfig.getInstance().enabled) return;
            int hearts = LifestealData.getHearts(newPlayer);
            applyHealthModifier(newPlayer, hearts);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!LifestealConfig.getInstance().enabled) return;
            ServerPlayer player = handler.getPlayer();
            int hearts = LifestealData.getHearts(player);

            if (hearts == 0) {
                hearts = LifestealConfig.getInstance().startingHearts;
                LifestealData.setHearts(player, hearts);
            }
            applyHealthModifier(player, hearts);
        });

        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            LifestealData.copyData(oldPlayer, newPlayer);
        });

        LOGGER.info("Lifesteal Mod initialized!");
    }

    public static void applyHealthModifier(ServerPlayer player, int hearts) {
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr == null) return;

        healthAttr.removeModifier(HEALTH_MODIFIER_ID);

        double modifierValue = (hearts * 2.0) - 20.0;

        AttributeModifier modifier = new AttributeModifier(
            HEALTH_MODIFIER_ID,
            modifierValue,
            AttributeModifier.Operation.ADD_VALUE
        );

        healthAttr.addPermanentModifier(modifier);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void banPlayer(ServerPlayer player) {
        player.sendSystemMessage(
            Component.literal("§4§l☠ You have been eliminated! You lost all your hearts.")
        );

        var server = player.getServer();
        if (server == null) return;

        var banList = server.getPlayerList().getBans();
        var entry = new net.minecraft.server.players.UserBanListEntry(
            player.getGameProfile(),
            null,
            MOD_ID,
            null,
            "Lost all hearts in Lifesteal"
        );
        banList.add(entry);

        player.connection.disconnect(Component.literal("§c§lYou have been eliminated!\n§7You lost all your hearts in Lifesteal.\n§7Ask an admin or use a Revive Beacon to return."));
    }
}
