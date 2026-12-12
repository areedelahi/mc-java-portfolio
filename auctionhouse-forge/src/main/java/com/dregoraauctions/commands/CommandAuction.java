package com.dregoraauctions.commands;

import com.dregoraauctions.data.AuctionData;
import com.dregoraauctions.gui.AuctionGui;
import com.dregoraauctions.gui.GuiManager;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandAuction extends CommandBase {
    @Override public String getName() { return "ah"; }
    @Override public String getUsage(ICommandSender s) { return "/ah [sell <price>|search <query>|mylistings]"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) sender;

        if (args.length == 0) {
            AuctionGui.openMainView(player, 1);
            return;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "sell":
                handleSell(player, server, args);
                break;
            case "search":
                handleSearch(player, args);
                break;
            case "mylistings":
                AuctionGui.openMyListings(player);
                break;
            default:
                showHelp(player);
                break;
        }
    }

    private void handleSell(EntityPlayerMP player, MinecraftServer server, String[] args) {
        if (args.length < 2) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ah sell <price>"));
            return;
        }
        long price = com.dregoraauctions.gui.AuctionGui.parseShortNumber(args[1]);
        if (price <= 0) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid price: " + args[1] + " (Try: 5000, 5k, 1.5m)"));
            return;
        }

        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Hold an item in your main hand to sell it."));
            return;
        }

        AuctionData ad = AuctionData.get(server.getWorld(0));
        String error = ad.addListing(player.getUniqueID(), player.getName(), held, price);
        if (error != null) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + error));
            return;
        }

        String itemName = held.getDisplayName();
        int count = held.getCount();
        player.getHeldItemMainhand().setCount(0);

        long duration = ad.getAuctionDurationHours();
        player.sendMessage(new TextComponentString(TextFormatting.GREEN + "Listed "
                + TextFormatting.WHITE + count + "x " + itemName
                + TextFormatting.GREEN + " for "
                + TextFormatting.GOLD + String.format("%,d", price) + " coins"
                + TextFormatting.GREEN + "! Expires in " + duration + "h."));
    }

    private void handleSearch(EntityPlayerMP player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /ah search <query>"));
            return;
        }
        String query = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
        AuctionGui.openMainView(player, 1, query, GuiManager.SortMode.NEWEST);
    }

    private void showHelp(EntityPlayerMP player) {
        player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Usage:"));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /ah" + TextFormatting.GRAY + " - Browse auction house"));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /ah sell <price>" + TextFormatting.GRAY + " - Sell held item"));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /ah search <query>" + TextFormatting.GRAY + " - Search listings"));
        player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /ah mylistings" + TextFormatting.GRAY + " - View your listings"));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable net.minecraft.util.math.BlockPos pos) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "sell", "search", "mylistings");
        return Collections.emptyList();
    }
}
