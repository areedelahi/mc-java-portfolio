package com.dregoraauctions.commands;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.config.RankManager;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.PlaytimeData;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import javax.annotation.Nullable;
import java.util.*;

public class CommandAdmin extends CommandBase {
    @Override public String getName() { return "ahadmin"; }
    @Override public String getUsage(ICommandSender s) { return "/ahadmin <give|take|setrank|removerank|inspect|reloadconfig|ranks>"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) { showHelp(sender); return; }
        String sub = args[0].toLowerCase();
        switch (sub) {
            case "give": handleGiveTake(server, sender, args, true); break;
            case "take": handleGiveTake(server, sender, args, false); break;
            case "setrank": handleSetRank(server, sender, args); break;
            case "removerank": handleRemoveRank(server, sender, args); break;
            case "inspect": handleInspect(server, sender, args); break;
            case "reloadconfig": handleReload(sender); break;
            case "ranks": handleListRanks(sender); break;
            case "addshop": handleAddShop(sender, args); break;
            default: showHelp(sender); break;
        }
    }

    private void showHelp(ICommandSender s) {
        s.sendMessage(new TextComponentString(TextFormatting.GOLD + "=== AuctionHouse Admin ==="));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin give <coins|gems> <player> <amount>"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin take <coins|gems> <player> <amount>"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin setrank <player> <rank>"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin removerank <player>"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin inspect <player>"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin ranks" + TextFormatting.GRAY + " - List all ranks"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin addshop <price> [description]" + TextFormatting.GRAY + " - Add held item to shop"));
        s.sendMessage(new TextComponentString(TextFormatting.YELLOW + "/ahadmin reloadconfig"));
    }

    private void handleGiveTake(MinecraftServer server, ICommandSender sender, String[] args, boolean give) {
        if (args.length < 4) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ahadmin " + (give ? "give" : "take") + " <coins|gems> <player> <amount>"));
            return;
        }
        String type = args[1].toLowerCase();
        
        EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(args[2]);
        java.util.UUID targetId = null;
        String targetName = args[2];
        if (target != null) {
            targetId = target.getUniqueID();
        } else {
            com.mojang.authlib.GameProfile profile = server.getPlayerProfileCache().getGameProfileForUsername(args[2]);
            if (profile != null) {
                targetId = profile.getId();
                targetName = profile.getName();
            }
        }
        if (targetId == null) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Player not found: " + args[2])); return; }
        
        long amount = com.dregoraauctions.gui.AuctionGui.parseShortNumber(args[3]);
        if (amount <= 0) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid amount. Try: 500, 10k, 1.5m, 2b"));
            return;
        }
        CurrencyData cd = CurrencyData.get(server.getWorld(0));
        if (type.equals("coins")) {
            if (give) cd.addCoins(targetId, amount);
            else if (!cd.removeCoins(targetId, amount)) {
                sender.sendMessage(new TextComponentString(TextFormatting.RED + "Insufficient coins.")); return;
            }
        } else if (type.equals("gems")) {
            if (give) cd.addGems(targetId, amount);
            else if (!cd.removeGems(targetId, amount)) {
                sender.sendMessage(new TextComponentString(TextFormatting.RED + "Insufficient gems.")); return;
            }
        } else { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Use 'coins' or 'gems'.")); return; }
        
        if (target != null) {
            ScoreboardHelper.updateScores(target, cd.getCoins(targetId), cd.getGems(targetId));
            target.sendMessage(new TextComponentString(TextFormatting.GREEN + (give ? "Received " : "Lost ") + String.format("%,d", amount) + " " + type + " (admin)."));
        }
        
        String action = give ? "Gave" : "Took";
        sender.sendMessage(new TextComponentString(TextFormatting.GREEN + action + " " + String.format("%,d", amount) + " " + type + (give ? " to " : " from ") + targetName));
    }

    private void handleSetRank(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 3) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ahadmin setrank <player> <rank>")); return; }
        EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(args[1]);
        if (target == null) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Player not online: " + args[1])); return; }
        RankManager rm = AuctionHouseMod.getRankManager();
        if (!rm.setPlayerRank(target.getUniqueID(), args[2])) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Unknown rank: " + args[2] + ". Use /ahadmin ranks."));
            return;
        }
        sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Set " + target.getName() + "'s rank to " + args[2]
                + " (" + rm.getGemsPerHour(target.getUniqueID()) + " gems/hr)"));
        target.sendMessage(new TextComponentString(TextFormatting.GREEN + "Your rank has been set to " + TextFormatting.YELLOW + args[2]
                + TextFormatting.GREEN + "! You now earn " + TextFormatting.AQUA + rm.getGemsPerHour(target.getUniqueID()) + " gems/hr"));
    }

    private void handleRemoveRank(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ahadmin removerank <player>")); return; }
        EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(args[1]);
        if (target == null) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Player not online: " + args[1])); return; }
        AuctionHouseMod.getRankManager().removePlayerRank(target.getUniqueID());
        sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Removed rank from " + target.getName()));
    }

    private void handleReload(ICommandSender sender) {
        AuctionHouseMod.getRankManager().reloadConfig();
        AuctionHouseMod.getShopManager().reloadConfig();
        AuctionHouseMod.getScoreboardConfig().reloadConfig();
        if (AuctionHouseMod.getAuctionConfig() != null) {
            AuctionHouseMod.getAuctionConfig().reloadConfig();
        }
        sender.sendMessage(new TextComponentString(TextFormatting.GREEN + "Reloaded configurations for ranks, shop, scoreboard, and auction settings."));
    }

    private void handleAddShop(ICommandSender sender, String[] args) {
        if (!(sender instanceof EntityPlayerMP)) {
            sender.sendMessage(new TextComponentString(TextFormatting.RED + "Only players can use this command."));
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) sender;

        if (args.length < 2) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ahadmin addshop <price> [description...]"));
            return;
        }

        long price = com.dregoraauctions.gui.AuctionGui.parseShortNumber(args[1]);
        if (price <= 0) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid price: " + args[1] + ". Try: 500, 10k, 1.5m"));
            return;
        }

        if (price <= 0) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Price must be positive."));
            return;
        }

        net.minecraft.item.ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Hold an item in your main hand to add it to the shop."));
            return;
        }

        String description = "";
        if (args.length > 2) {
            description = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        }

        AuctionHouseMod.getShopManager().addShopItem(held, (int) price, description);

        String itemName = held.getDisplayName();
        player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Added "
                + TextFormatting.WHITE + held.getCount() + "x " + itemName
                + TextFormatting.GREEN + " to the Gem Shop for "
                + TextFormatting.AQUA + price + " gems"
                + TextFormatting.GREEN + "!"));
    }

    private void handleInspect(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length < 2) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ahadmin inspect <player>")); return; }
        EntityPlayerMP target = server.getPlayerList().getPlayerByUsername(args[1]);
        if (target == null) { sender.sendMessage(new TextComponentString(TextFormatting.RED + "Player not online: " + args[1])); return; }
        CurrencyData cd = CurrencyData.get(server.getWorld(0));
        RankManager rm = AuctionHouseMod.getRankManager();
        PlaytimeData pd = PlaytimeData.get(server.getWorld(0));
        sender.sendMessage(new TextComponentString(TextFormatting.GOLD + "=== " + target.getName() + " ==="));
        sender.sendMessage(new TextComponentString(TextFormatting.GOLD + "Coins: " + TextFormatting.WHITE + String.format("%,d", cd.getCoins(target.getUniqueID()))));
        sender.sendMessage(new TextComponentString(TextFormatting.AQUA + "Gems: " + TextFormatting.WHITE + String.format("%,d", cd.getGems(target.getUniqueID()))));
        sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Rank: " + TextFormatting.WHITE + rm.getPlayerRank(target.getUniqueID())
                + " (" + rm.getGemsPerHour(target.getUniqueID()) + " gems/hr)"));
        sender.sendMessage(new TextComponentString(TextFormatting.GRAY + "Playtime: " + TextFormatting.WHITE + pd.getFormattedPlaytime(target.getUniqueID())));
    }

    private void handleListRanks(ICommandSender sender) {
        RankManager rm = AuctionHouseMod.getRankManager();
        sender.sendMessage(new TextComponentString(TextFormatting.GOLD + "=== Ranks ==="));
        sender.sendMessage(new TextComponentString(TextFormatting.GRAY + "default: " + TextFormatting.AQUA + rm.getDefaultGemsPerHour() + " gems/hr"));
        for (Map.Entry<String, Integer> e : rm.getAllRanks().entrySet()) {
            sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + e.getKey() + ": " + TextFormatting.AQUA + e.getValue() + " gems/hr"));
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos pos) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "give", "take", "setrank", "removerank", "inspect", "reloadconfig", "ranks");
        if (args.length == 2 && (args[0].equals("give") || args[0].equals("take"))) return getListOfStringsMatchingLastWord(args, "coins", "gems");
        if (args.length == 3 && (args[0].equals("give") || args[0].equals("take"))) return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        if (args.length == 2 && (args[0].equals("setrank") || args[0].equals("removerank") || args[0].equals("inspect")))
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        if (args.length == 3 && args[0].equals("setrank"))
            return getListOfStringsMatchingLastWord(args, AuctionHouseMod.getRankManager().getAllRanks().keySet());
        return Collections.emptyList();
    }
}
