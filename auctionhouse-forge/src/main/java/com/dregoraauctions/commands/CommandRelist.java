package com.dregoraauctions.commands;

import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.OrderData;
import com.dregoraauctions.gui.AuctionGui;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandRelist extends CommandBase {

    @Override public String getName() { return "relist"; }
    @Override public String getUsage(ICommandSender s) { return "/relist <buy_price> <sell_price> <max_quantity> \u2014 Auto-buy & relist held item"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return sender instanceof EntityPlayerMP; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP player = (EntityPlayerMP) sender;

        if (args.length < 3) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Usage: /relist <buy_price> <sell_price> <max_quantity>"));
            player.sendMessage(new TextComponentString(TextFormatting.GRAY + "Hold the item you want to auto-buy and relist."));
            return;
        }

        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Hold the item you want to relist in your main hand!"));
            return;
        }

        long buyPrice = AuctionGui.parseShortNumber(args[0]);
        long sellPrice = AuctionGui.parseShortNumber(args[1]);

        if (buyPrice <= 0) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Invalid buy price. Try: 500, 10k, 1.5m"));
            return;
        }
        if (sellPrice <= buyPrice) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Sell price must be higher than buy price!"));
            return;
        }

        int maxQuantity = (int) AuctionGui.parseShortNumber(args[2]);
        if (maxQuantity <= 0) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + "Quantity must be greater than 0!"));
            return;
        }

        OrderData od = OrderData.get(server.getWorld(0));
        CurrencyData cd = CurrencyData.get(server.getWorld(0));

        String error = od.createRelistOrder(player.getUniqueID(), player.getName(), held, buyPrice, sellPrice, maxQuantity, cd);
        if (error != null) {
            player.sendMessage(new TextComponentString(TextFormatting.RED + error));
            return;
        }

        player.sendMessage(new TextComponentString(
                TextFormatting.GREEN + "Relist order created for "
                + TextFormatting.WHITE + held.getDisplayName()
                + TextFormatting.GREEN + "!"));
        player.sendMessage(new TextComponentString(
                TextFormatting.GRAY + "Buying at " + TextFormatting.GOLD + AuctionGui.formatShortNumber(buyPrice) + " coins"
                + TextFormatting.GRAY + ", auto-listing at " + TextFormatting.GOLD + AuctionGui.formatShortNumber(sellPrice) + " coins/item"
                + TextFormatting.GRAY + "."));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos pos) {
        return Collections.emptyList();
    }
}
