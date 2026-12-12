package com.dregoraauctions.commands;

import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.config.RankManager;
import com.dregoraauctions.data.PlaytimeData;
import com.dregoraauctions.AuctionHouseMod;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import java.util.Arrays;
import java.util.List;

public class CommandBalance extends CommandBase {

    @Override
    public String getName() {
        return "balance";
    }

    @Override
    public List<String> getAliases() {
        return Arrays.asList("bal");
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/balance";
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

        EntityPlayerMP player = (EntityPlayerMP) sender;
        java.util.UUID targetUUID = player.getUniqueID();
        String targetName = player.getName();
        boolean isSelf = true;

        if (args.length >= 1) {
            com.mojang.authlib.GameProfile profile = server.getPlayerProfileCache().getGameProfileForUsername(args[0]);
            if (profile == null || profile.getId() == null) {
                player.sendMessage(new TextComponentString(TextFormatting.RED + "Player not found."));
                return;
            }
            targetUUID = profile.getId();
            targetName = profile.getName();
            isSelf = targetUUID.equals(player.getUniqueID());
        }

        CurrencyData currencyData = CurrencyData.get(server.getWorld(0));
        RankManager rankManager = AuctionHouseMod.getRankManager();
        PlaytimeData playtimeData = PlaytimeData.get(server.getWorld(0));
        com.dregoraauctions.data.CombatData combatData = com.dregoraauctions.data.CombatData.get(server.getWorld(0));

        long coins = currencyData.getCoins(targetUUID);
        long gems = currencyData.getGems(targetUUID);
        int kills = combatData.getKills(targetUUID);
        int deaths = combatData.getDeaths(targetUUID);
        String rank = rankManager.getPlayerRank(targetUUID);
        int gemsPerHour = rankManager.getGemsPerHour(targetUUID);
        String playtime = playtimeData.getFormattedPlaytime(targetUUID);

        player.sendMessage(new TextComponentString(""));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "" + TextFormatting.BOLD + "  ═══ " + (isSelf ? "Your" : targetName + "'s") + " Balance ═══"));
        player.sendMessage(new TextComponentString(""));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  \u26C1 Coins: " + TextFormatting.WHITE + formatNumber(coins)));
        player.sendMessage(new TextComponentString(TextFormatting.AQUA + "  \u2666 Gems:  " + TextFormatting.WHITE + formatNumber(gems)));
        player.sendMessage(new TextComponentString(TextFormatting.RED + "  \u2694 Kills: " + TextFormatting.WHITE + formatNumber(kills)));
        player.sendMessage(new TextComponentString(TextFormatting.GRAY + "  \u2620 Deaths: " + TextFormatting.WHITE + formatNumber(deaths)));
        player.sendMessage(new TextComponentString(""));
        player.sendMessage(new TextComponentString(TextFormatting.GRAY + "  Rank: " + TextFormatting.YELLOW + rank
                + TextFormatting.GRAY + " (" + TextFormatting.AQUA + gemsPerHour + " gem" + (gemsPerHour != 1 ? "s" : "") + "/hr" + TextFormatting.GRAY + ")"));
        player.sendMessage(new TextComponentString(TextFormatting.GRAY + "  Playtime: " + TextFormatting.WHITE + playtime));
        player.sendMessage(new TextComponentString(""));
    }

    private String formatNumber(long number) {
        return String.format("%,d", number);
    }
}
