package com.echoesofthevoid.echoes.debug;

import com.echoesofthevoid.echoes.herobrine.HerobrineSightingScheduler;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class DebugCommands {
    private DebugCommands() {}

    public static void register(com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher,
                                net.minecraft.commands.CommandBuildContext buildContext,
                                Commands.CommandSelection selection) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("debug")
            .requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER));

        root.then(Commands.literal("herobrine").executes(context -> {
            if (context.getSource().getPlayer() == null) {
                send(context.getSource(), "Run this command as a player in Alpha Era.");
                return 0;
            }
            boolean triggered = HerobrineSightingScheduler.trigger(context.getSource().getPlayer());
            send(context.getSource(), triggered
                ? "Triggered a Herobrine sighting."
                : "Enter echoes_of_the_void:alpha_era first.");
            return triggered ? 1 : 0;
        }));

        root.then(Commands.literal("escape").executes(context -> {
            if (context.getSource().getPlayer() == null) {
                send(context.getSource(), "Run this command as a player.");
                return 0;
            }
            net.minecraft.server.level.ServerPlayer player = context.getSource().getPlayer();
            com.echoesofthevoid.echoes.corruption.AlphaProgressTracker tracker = 
                com.echoesofthevoid.echoes.corruption.AlphaProgressTracker.getOrCreate(
                    player.level().getServer().overworld().getDataStorage()
                );
            for (long d = 0; d < 10; d++) {
                tracker.recordPlea(player.getUUID(), d);
            }
            com.echoesofthevoid.echoes.corruption.AlphaExitHandler.releasePlayer(player, tracker);
            send(context.getSource(), "Triggered Alpha escape.");
            return 1;
        }));

        root.then(Commands.literal("plea").executes(context -> {
            if (context.getSource().getPlayer() == null) {
                send(context.getSource(), "Run this command as a player.");
                return 0;
            }
            net.minecraft.server.level.ServerPlayer player = context.getSource().getPlayer();
            String dim = player.level().dimension().identifier().toString();
            if (!dim.equals("echoes_of_the_void:alpha_era")) {
                send(context.getSource(), "Enter echoes_of_the_void:alpha_era first.");
                return 0;
            }
            com.echoesofthevoid.echoes.corruption.AlphaProgressTracker tracker = 
                com.echoesofthevoid.echoes.corruption.AlphaProgressTracker.getOrCreate(
                    player.level().getServer().overworld().getDataStorage()
                );
            long currentDay = player.level().getOverworldClockTime() / 24000L;
            if (!tracker.isTrapped(player.getUUID())) {
                tracker.trapPlayer(player, 0, 0, 0, player.getYRot(), player.getXRot(), currentDay);
            }
            int before = tracker.getOrCreate(player.getUUID()).daysWithPlea.size();
            tracker.recordPlea(player.getUUID(), before);
            int count = tracker.getOrCreate(player.getUUID()).daysWithPlea.size();
            send(context.getSource(), "Recorded plea (" + count + "/10 days).");
            if (tracker.getOrCreate(player.getUUID()).hasMetEscapeCondition()) {
                com.echoesofthevoid.echoes.corruption.AlphaExitHandler.releasePlayer(player, tracker);
            }
            return 1;
        }));

        dispatcher.register(root);
    }

    private static void send(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal("[Echoes Debug] " + message), false);
    }
}