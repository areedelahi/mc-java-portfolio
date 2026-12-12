package com.dregoraauctions.commands;

import com.dregoraauctions.data.OrderData;
import com.dregoraauctions.gui.GuiManager;
import com.dregoraauctions.gui.AuctionGui;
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

public class CommandOrders extends CommandBase {
    @Override public String getName() { return "orders"; }
    @Override public String getUsage(ICommandSender s) { return "/orders [my|collect]"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public List<String> getAliases() { return Collections.singletonList("order"); }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) sender;

        if (args.length == 0) {
            AuctionGui.openBrowseOrders(player, 1, null, GuiManager.SortMode.PRICE_HIGH);
            return;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "my":
            case "myorders":
                AuctionGui.openMyOrders(player);
                break;
            case "collect":
                AuctionGui.openMyOrders(player);
                break;
            default:
                player.sendMessage(new TextComponentString(TextFormatting.YELLOW + "Usage:"));
                player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /orders" + TextFormatting.GRAY + " - Browse buy orders"));
                player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /orders my" + TextFormatting.GRAY + " - View your orders"));
                player.sendMessage(new TextComponentString(TextFormatting.GOLD + "  /orders collect" + TextFormatting.GRAY + " - Collect filled items"));
                break;
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable net.minecraft.util.math.BlockPos pos) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "my", "collect");
        return Collections.emptyList();
    }
}
