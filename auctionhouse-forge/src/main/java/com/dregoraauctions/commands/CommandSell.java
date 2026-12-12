package com.dregoraauctions.commands;

import com.dregoraauctions.data.BuyOrder;
import com.dregoraauctions.data.CollectionsData;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.OrderData;
import com.dregoraauctions.data.SellBlacklistData;
import com.dregoraauctions.gui.AuctionGui;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CommandSell extends CommandBase {

    @Override public String getName() { return "sell"; }
    @Override public String getUsage(ICommandSender sender) { return "/sell \u2014 Open the Quick Sell GUI"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return sender instanceof EntityPlayerMP; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) return;
        EntityPlayerMP player = (EntityPlayerMP) sender;
        AuctionGui.openSellGui(player);
    }

    // -------------------------------------------------------------------------
    // Static helpers called from the GUI click handler
    // -------------------------------------------------------------------------

    /**
     * Scans the player's inventory and shulker boxes for sellable items (those
     * matching an active buy order and not blacklisted), without selling anything.
     *
     * @return long[]{totalItems, estimatedCoins}
     */
    public static long[] scanSellableItems(EntityPlayerMP player) {
        MinecraftServer server = player.getServer();
        if (server == null) return new long[]{0, 0};

        OrderData orderData = OrderData.get(server.getWorld(0));
        SellBlacklistData blacklist = SellBlacklistData.get(server.getWorld(0));
        List<BuyOrder> allOrders = orderData.getFilteredOrders(null, com.dregoraauctions.gui.GuiManager.SortMode.PRICE_HIGH);

        long totalItems = 0;
        long totalCoins = 0;

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof net.minecraft.item.ItemShulkerBox) {
                NBTTagCompound tag = stack.getTagCompound();
                if (tag == null || !tag.hasKey("BlockEntityTag")) continue;
                NBTTagList items = tag.getCompoundTag("BlockEntityTag").getTagList("Items", Constants.NBT.TAG_COMPOUND);
                for (int i = 0; i < items.tagCount(); i++) {
                    ItemStack slotStack = new ItemStack(items.getCompoundTagAt(i));
                    if (slotStack.isEmpty() || blacklist.isBlacklisted(player.getUniqueID(), slotStack)) continue;
                    BuyOrder best = findBestOrder(slotStack, allOrders, player.getUniqueID());
                    if (best == null) continue;
                    int n = Math.min(slotStack.getCount(), best.getRemaining());
                    totalItems += n;
                    totalCoins += (long) n * best.getPricePerItem();
                }
            } else {
                if (blacklist.isBlacklisted(player.getUniqueID(), stack)) continue;
                BuyOrder best = findBestOrder(stack, allOrders, player.getUniqueID());
                if (best == null) continue;
                int n = Math.min(stack.getCount(), best.getRemaining());
                totalItems += n;
                totalCoins += (long) n * best.getPricePerItem();
            }
        }

        return new long[]{totalItems, totalCoins};
    }

    /**
     * Performs the actual quick sell — same logic as before, but now respects
     * the sell blacklist and records sales to CollectionsData.
     */
    public static void doSell(EntityPlayerMP player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        OrderData orderData = OrderData.get(server.getWorld(0));
        CurrencyData currencyData = CurrencyData.get(server.getWorld(0));
        SellBlacklistData blacklist = SellBlacklistData.get(server.getWorld(0));
        CollectionsData collections = CollectionsData.get(server.getWorld(0));

        List<BuyOrder> allOrders = orderData.getFilteredOrders(null, com.dregoraauctions.gui.GuiManager.SortMode.PRICE_HIGH);

        long totalEarned = 0;
        int totalSold = 0;
        Map<UUID, Integer> buyerNotifications = new HashMap<>();

        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof net.minecraft.item.ItemShulkerBox) {
                long[] result = sellFromShulker(player, stack, allOrders, orderData, currencyData, collections, blacklist, buyerNotifications);
                totalEarned += result[0];
                totalSold += (int) result[1];
            } else {
                if (blacklist.isBlacklisted(player.getUniqueID(), stack)) continue;
                long[] result = trySellStack(player, stack, slot, allOrders, orderData, currencyData, collections, blacklist, buyerNotifications);
                totalEarned += result[0];
                totalSold += (int) result[1];
            }
        }

        if (totalSold == 0) {
            player.sendMessage(new TextComponentString(TextFormatting.GRAY + "No items in your inventory matched any active buy orders."));
        } else {
            com.dregoraauctions.util.ScoreboardHelper.updateScores(player,
                    currencyData.getCoins(player.getUniqueID()),
                    currencyData.getGems(player.getUniqueID()));
            player.sendMessage(new TextComponentString(
                    TextFormatting.GREEN + "Sold " + TextFormatting.WHITE + String.format("%,d", totalSold)
                    + TextFormatting.GREEN + " item(s) for "
                    + TextFormatting.GOLD + String.format("%,d", totalEarned) + " coins"
                    + TextFormatting.GREEN + "!"));

            for (Map.Entry<UUID, Integer> entry : buyerNotifications.entrySet()) {
                EntityPlayerMP buyer = server.getPlayerList().getPlayerByUUID(entry.getKey());
                if (buyer != null) {
                    buyer.sendMessage(new TextComponentString(TextFormatting.GREEN + player.getName()
                            + " sold " + entry.getValue() + " items to your buy order(s)!"));
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static long[] sellFromShulker(EntityPlayerMP player, ItemStack shulkerStack,
                                          List<BuyOrder> orders, OrderData orderData,
                                          CurrencyData currencyData, CollectionsData collections,
                                          SellBlacklistData blacklist,
                                          Map<UUID, Integer> buyerNotifications) {
        long totalEarned = 0;
        int totalSold = 0;

        NBTTagCompound shulkerTag = shulkerStack.getTagCompound();
        if (shulkerTag == null || !shulkerTag.hasKey("BlockEntityTag")) return new long[]{0, 0};
        NBTTagCompound blockEntityTag = shulkerTag.getCompoundTag("BlockEntityTag");
        if (!blockEntityTag.hasKey("Items")) return new long[]{0, 0};

        NBTTagList itemsList = blockEntityTag.getTagList("Items", Constants.NBT.TAG_COMPOUND);
        boolean changed = false;

        for (int i = 0; i < itemsList.tagCount(); i++) {
            NBTTagCompound slotTag = itemsList.getCompoundTagAt(i);
            ItemStack slotStack = new ItemStack(slotTag);
            if (slotStack.isEmpty()) continue;
            if (blacklist.isBlacklisted(player.getUniqueID(), slotStack)) continue;

            BuyOrder best = findBestOrder(slotStack, orders, player.getUniqueID());
            if (best == null) continue;

            int toSell = Math.min(slotStack.getCount(), best.getRemaining());
            if (toSell <= 0) continue;

            String err = orderData.fillOrder(best.getId(), player.getUniqueID(), slotStack, toSell,
                    currencyData, player.getServer().getWorld(0));
            if (err != null) continue;

            totalEarned += (long) toSell * best.getPricePerItem();
            totalSold += toSell;
            collections.recordSale(player.getUniqueID(), player.getName(), slotStack, toSell);
            buyerNotifications.merge(best.getBuyerUUID(), toSell, Integer::sum);

            slotStack.shrink(toSell);
            changed = true;

            if (slotStack.isEmpty()) {
                itemsList.removeTag(i);
                i--;
            } else {
                slotTag.setByte("Count", (byte) slotStack.getCount());
            }
        }

        if (changed) {
            blockEntityTag.setTag("Items", itemsList);
            shulkerTag.setTag("BlockEntityTag", blockEntityTag);
            shulkerStack.setTagCompound(shulkerTag);
        }

        return new long[]{totalEarned, totalSold};
    }

    private static long[] trySellStack(EntityPlayerMP player, ItemStack stack, int slot,
                                       List<BuyOrder> orders, OrderData orderData,
                                       CurrencyData currencyData, CollectionsData collections,
                                       SellBlacklistData blacklist,
                                       Map<UUID, Integer> buyerNotifications) {
        BuyOrder best = findBestOrder(stack, orders, player.getUniqueID());
        if (best == null) return new long[]{0, 0};

        int toSell = Math.min(stack.getCount(), best.getRemaining());
        if (toSell <= 0) return new long[]{0, 0};

        String err = orderData.fillOrder(best.getId(), player.getUniqueID(), stack, toSell,
                currencyData, player.getServer().getWorld(0));
        if (err != null) return new long[]{0, 0};

        long earned = (long) toSell * best.getPricePerItem();
        collections.recordSale(player.getUniqueID(), player.getName(), stack, toSell);
        buyerNotifications.merge(best.getBuyerUUID(), toSell, Integer::sum);

        stack.shrink(toSell);
        player.inventory.setInventorySlotContents(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);

        return new long[]{earned, toSell};
    }

    public static BuyOrder findBestOrder(ItemStack stack, List<BuyOrder> orders, UUID sellerUUID) {
        BuyOrder best = null;
        long bestPrice = -1;
        for (BuyOrder order : orders) {
            if (order.getBuyerUUID().equals(sellerUUID)) continue;
            if (order.isComplete() || order.isExpired()) continue;
            if (!order.matchesItem(stack)) continue;
            if (order.getRemaining() <= 0) continue;
            if (order.getPricePerItem() > bestPrice) {
                bestPrice = order.getPricePerItem();
                best = order;
            }
        }
        return best;
    }
}
