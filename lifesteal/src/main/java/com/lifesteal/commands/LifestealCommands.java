package com.lifesteal.commands;

import com.lifesteal.LifestealMod;
import com.lifesteal.config.LifestealConfig;
import com.lifesteal.data.LifestealData;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanListEntry;

public class LifestealCommands {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {

            dispatcher.register(Commands.literal("lifesteal")
                .then(Commands.literal("hearts")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        int hearts = LifestealData.getHearts(player);
                        ctx.getSource().sendSuccess(() ->
                            Component.literal("§d♥ You have §b" + hearts + "§d hearts (max: " + LifestealConfig.getInstance().maxHearts + ")"), false);
                        return hearts;
                    })
                )

                .then(Commands.literal("set")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("hearts", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> {
                                ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                int hearts = IntegerArgumentType.getInteger(ctx, "hearts");
                                LifestealData.setHearts(target, hearts);
                                LifestealMod.applyHealthModifier(target, hearts);
                                ctx.getSource().sendSuccess(() ->
                                    Component.literal("§aSet §b" + target.getName().getString() + "§a's hearts to §b" + hearts), false);
                                target.sendSystemMessage(
                                    Component.literal("§d♥ An admin set your hearts to §b" + hearts));
                                return hearts;
                            })
                        )
                    )
                )

                .then(Commands.literal("give")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("hearts", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> {
                                ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                int amount = IntegerArgumentType.getInteger(ctx, "hearts");
                                int current = LifestealData.getHearts(target);
                                int newHearts = Math.min(current + amount, LifestealConfig.getInstance().maxHearts);
                                LifestealData.setHearts(target, newHearts);
                                LifestealMod.applyHealthModifier(target, newHearts);
                                ctx.getSource().sendSuccess(() ->
                                    Component.literal("§aGave §b" + amount + "§a heart(s) to §b" + target.getName().getString() + "§a. They now have §b" + newHearts), false);
                                target.sendSystemMessage(
                                    Component.literal("§a♥ You received §b" + amount + "§a heart(s)! You now have §b" + newHearts));
                                return newHearts;
                            })
                        )
                    )
                )

                .then(Commands.literal("revive")
                    .requires(src -> src.hasPermission(2))
                    .then(Commands.argument("playerName", StringArgumentType.word())
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "playerName");
                            var server = ctx.getSource().getServer();
                            var banList = server.getPlayerList().getBans();

                            var profile = server.getProfileCache().get(name);
                            if (profile.isPresent()) {
                                var gameProfile = profile.get();
                                var entry = banList.get(gameProfile);
                                if (entry != null) {
                                    banList.remove(gameProfile);
                                    ctx.getSource().sendSuccess(() ->
                                        Component.literal("§a✓ Revived §b" + name + "§a! They will start with §b" +
                                            LifestealConfig.getInstance().reviveStartingHearts + "§a heart(s)."), false);

                                    ServerPlayer onlinePlayer = server.getPlayerList().getPlayerByName(name);
                                    if (onlinePlayer != null) {
                                        LifestealData.setHearts(onlinePlayer, LifestealConfig.getInstance().reviveStartingHearts);
                                        LifestealMod.applyHealthModifier(onlinePlayer, LifestealConfig.getInstance().reviveStartingHearts);
                                    }
                                } else {
                                    ctx.getSource().sendFailure(Component.literal("§c" + name + " is not banned."));
                                }
                            } else {
                                ctx.getSource().sendFailure(Component.literal("§cPlayer not found: " + name));
                            }
                            return 1;
                        })
                    )
                )

                .then(Commands.literal("reload")
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        LifestealConfig.reload();
                        ctx.getSource().sendSuccess(() ->
                            Component.literal("§a✓ Lifesteal config reloaded!"), false);
                        return 1;
                    })
                )

                .then(Commands.literal("toggle")
                    .requires(src -> src.hasPermission(2))
                    .executes(ctx -> {
                        LifestealConfig config = LifestealConfig.getInstance();
                        config.enabled = !config.enabled;
                        LifestealConfig.save();
                        String state = config.enabled ? "§aENABLED" : "§cDISABLED";
                        ctx.getSource().sendSuccess(() ->
                            Component.literal("§dLifesteal is now " + state), true);
                        return config.enabled ? 1 : 0;
                    })
                )

                .then(Commands.literal("withdraw")
                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                            int current = LifestealData.getHearts(player);

                            if (current - amount < 1) {
                                ctx.getSource().sendFailure(Component.literal("§cYou can't withdraw that many hearts! You need at least 1 heart."));
                                return 0;
                            }

                            int newHearts = current - amount;
                            LifestealData.setHearts(player, newHearts);
                            LifestealMod.applyHealthModifier(player, newHearts);

                            var heartCrystal = com.lifesteal.items.ModItems.createHeartCrystal(amount);
                            if (!player.getInventory().add(heartCrystal)) {
                                player.drop(heartCrystal, false);
                            }

                            ctx.getSource().sendSuccess(() ->
                                Component.literal("§a♥ Withdrew §b" + amount + "§a heart(s). You now have §b" + newHearts + "§a hearts."), false);
                            return amount;
                        })
                    )
                )
            );
        });
    }
}
