package com.dregoraauctions.commands;

import com.dregoraauctions.duel.DuelData;
import com.dregoraauctions.duel.DuelGui;
import com.dregoraauctions.duel.DuelManager;
import com.dregoraauctions.data.CurrencyData;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextFormatting;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * /duel <player> [wager]  — opens kit selection GUI then sends challenge
 * /duel accept [player]   — accept a pending challenge
 * /duel decline [player]  — decline a pending challenge
 * /duel leave             — forfeit the current duel
 * /duel help              — usage info
 */
public class CommandDuel extends CommandBase {

    @Override
    public String getName() { return "duel"; }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/duel <player> [wager] | accept [player] | decline [player] | leave | help";
    }

    @Override
    public int getRequiredPermissionLevel() { return 0; }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args)
            throws CommandException {

        EntityPlayerMP player = (EntityPlayerMP) sender;

        if (args.length == 0) {
            sendHelp(player);
            return;
        }

        switch (args[0].toLowerCase()) {

            case "accept": {
                String challenger = args.length >= 2 ? args[1] : null;
                DuelManager.acceptDuel(player, challenger, server);
                break;
            }

            case "decline": {
                String challenger = args.length >= 2 ? args[1] : null;
                DuelManager.declineDuel(player, challenger, server);
                break;
            }

            case "leave":
            case "forfeit": {
                DuelManager.forfeitDuel(player, server);
                break;
            }

            case "help": {
                sendHelp(player);
                break;
            }

            default: {
                // /duel <player> [wager] — open kit selection GUI
                String targetName = args[0];
                EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(targetName);
                if (target == null) {
                    player.sendMessage(new net.minecraft.util.text.TextComponentString(
                            TextFormatting.RED + "Player '" + targetName + "' is not online."));
                    return;
                }
                if (target.getName().equals(player.getName())) {
                    player.sendMessage(new net.minecraft.util.text.TextComponentString(
                            TextFormatting.RED + "You cannot duel yourself."));
                    return;
                }

                long wager = 0;
                if (args.length >= 2) {
                    try {
                        wager = Long.parseLong(args[1]);
                        if (wager < 0) throw new NumberFormatException();
                    } catch (NumberFormatException e) {
                        player.sendMessage(new net.minecraft.util.text.TextComponentString(
                                TextFormatting.RED + "Invalid wager amount."));
                        return;
                    }
                }

                CurrencyData cd = CurrencyData.get(server.getWorld(0));
                if (wager > 0 && cd.getCoins(player.getUniqueID()) < wager) {
                    player.sendMessage(new net.minecraft.util.text.TextComponentString(
                            TextFormatting.RED + "You don't have enough coins for that wager."));
                    return;
                }

                DuelData data = DuelData.get(server.getWorld(0));
                if (data.isInDuel(player.getName())) {
                    player.sendMessage(new net.minecraft.util.text.TextComponentString(
                            TextFormatting.RED + "You are already in a duel! Use /duel leave to forfeit."));
                    return;
                }
                if (data.isInDuel(target.getName())) {
                    player.sendMessage(new net.minecraft.util.text.TextComponentString(
                            TextFormatting.RED + target.getName() + " is already in a duel."));
                    return;
                }
                if (!data.hasAnyArena()) {
                    player.sendMessage(new net.minecraft.util.text.TextComponentString(
                            TextFormatting.RED + "No arenas have been configured yet. Contact an admin."));
                    return;
                }
                DuelGui.openKitSelect(player, target, server, wager);
                break;
            }
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender,
                                           String[] args, net.minecraft.util.math.BlockPos pos) {
        if (args.length == 1) {
            // Could be a player name or subcommand
            return getListOfStringsMatchingLastWord(args,
                    "accept", "decline", "leave", "help");
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("accept")
                || args[0].equalsIgnoreCase("decline"))) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }

    private static void sendHelp(EntityPlayerMP player) {
        player.sendMessage(new net.minecraft.util.text.TextComponentString(
                TextFormatting.AQUA + "--- Duel Commands ---"));
        player.sendMessage(new net.minecraft.util.text.TextComponentString(
                TextFormatting.YELLOW + "/duel <player> [wager]" + TextFormatting.GRAY + " - Challenge a player (opens kit picker)"));
        player.sendMessage(new net.minecraft.util.text.TextComponentString(
                TextFormatting.YELLOW + "/duel accept [player]" + TextFormatting.GRAY + " - Accept a duel request"));
        player.sendMessage(new net.minecraft.util.text.TextComponentString(
                TextFormatting.YELLOW + "/duel decline [player]" + TextFormatting.GRAY + " - Decline a duel request"));
        player.sendMessage(new net.minecraft.util.text.TextComponentString(
                TextFormatting.YELLOW + "/duel leave" + TextFormatting.GRAY + " - Forfeit your current duel"));
    }
}
