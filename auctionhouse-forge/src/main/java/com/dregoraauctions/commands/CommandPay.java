package com.dregoraauctions.commands;

import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import java.util.Collections;
import java.util.List;

public class CommandPay extends CommandBase {

    @Override
    public String getName() {
        return "pay";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/pay <player> <amount>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "This command can only be used by players."));
            return;
        }

        if (args.length < 2) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /pay <player> <amount>"));
            return;
        }

        EntityPlayerMP senderPlayer = (EntityPlayerMP) sender;
        EntityPlayerMP targetPlayer = server.getPlayerList().getPlayerByUsername(args[0]);
        java.util.UUID targetId = null;
        String targetName = args[0];

        if (targetPlayer != null) {
            targetId = targetPlayer.getUniqueID();
        } else {
            com.mojang.authlib.GameProfile profile = server.getPlayerProfileCache().getGameProfileForUsername(args[0]);
            if (profile != null) {
                targetId = profile.getId();
                targetName = profile.getName();
            }
        }

        if (targetId == null) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Player '" + args[0] + "' not found."));
            return;
        }

        if (targetId.equals(senderPlayer.getUniqueID())) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "You can't pay yourself!"));
            return;
        }

        long amount = com.dregoraauctions.gui.AuctionGui.parseShortNumber(args[1]);
        if (amount <= 0) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid amount: " + args[1] + ". Try: 500, 10k, 1.5m, 2b"));
            return;
        }

        if (amount <= 0) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Amount must be positive."));
            return;
        }

        CurrencyData currencyData = CurrencyData.get(server.getWorld(0));

        if (!currencyData.removeCoins(senderPlayer.getUniqueID(), amount)) {
            long balance = currencyData.getCoins(senderPlayer.getUniqueID());
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Insufficient coins. You have: "
                    + TextFormatting.GOLD + String.format("%,d", balance)));
            return;
        }

        currencyData.addCoins(targetId, amount);

        ScoreboardHelper.updateScores(senderPlayer,
                currencyData.getCoins(senderPlayer.getUniqueID()),
                currencyData.getGems(senderPlayer.getUniqueID()));
        
        if (targetPlayer != null) {
            ScoreboardHelper.updateScores(targetPlayer,
                    currencyData.getCoins(targetId),
                    currencyData.getGems(targetId));
            String formattedAmount = String.format("%,d", amount);
            targetPlayer.sendMessage(new TextComponentString(TextFormatting.GREEN + "You received "
                    + TextFormatting.GOLD + formattedAmount + " coins"
                    + TextFormatting.GREEN + " from " + TextFormatting.WHITE + senderPlayer.getName()));
        }

        String formattedAmount = String.format("%,d", amount);
        senderPlayer.sendMessage(new TextComponentString(TextFormatting.GREEN + "You sent "
                + TextFormatting.GOLD + formattedAmount + " coins"
                + TextFormatting.GREEN + " to " + TextFormatting.WHITE + targetName));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, net.minecraft.util.math.BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }
}
