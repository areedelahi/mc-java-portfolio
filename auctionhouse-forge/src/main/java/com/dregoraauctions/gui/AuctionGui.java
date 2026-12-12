package com.dregoraauctions.gui;

import com.dregoraauctions.AuctionHouseMod;
import com.dregoraauctions.commands.CommandSell;
import com.dregoraauctions.data.AuctionData;
import com.dregoraauctions.data.AuctionListing;
import com.dregoraauctions.data.CollectionsData;
import com.dregoraauctions.data.CurrencyData;
import com.dregoraauctions.data.SellBlacklistData;
import com.dregoraauctions.util.ScoreboardHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import java.util.*;
import static com.dregoraauctions.gui.GuiManager.*;

import com.dregoraauctions.config.ShopManager;
import com.dregoraauctions.data.BuyOrder;
import com.dregoraauctions.data.OrderData;
import com.dregoraauctions.gui.SignInputHandler;

public class AuctionGui {

    public static void openMainView(EntityPlayerMP player, int page) {
        openMainView(player, page, null, SortMode.PRICE_HIGH);
    }

    public static void openMainView(EntityPlayerMP player, int page, String searchQuery, SortMode sortMode) {
        AuctionData ad = AuctionData.get(player.getServer().getWorld(0));

        boolean hasSearch = searchQuery != null && !searchQuery.isEmpty();
        int totalPages = hasSearch ? ad.getFilteredTotalPages(searchQuery, sortMode)
                                  : ad.getFilteredTotalPages(null, sortMode);
        page = Math.max(1, Math.min(page, totalPages));

        int totalListings = hasSearch ? ad.getFilteredTotalListings(searchQuery, sortMode)
                                     : ad.getFilteredTotalListings(null, sortMode);

        InventoryBasic inv = new InventoryBasic(hasSearch ? "\u00a76\u00a7lAuction \u00a7e\u00a7l\u27a4 " + searchQuery
                          : "\u00a76\u00a7lAuction House", true, 54);
        fillBorder(inv);

        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.GOLD_INGOT),
                "\u00a76\u00a7lAuction House",
                "\u00a77Listings: \u00a7f" + totalListings,
                hasSearch ? "\u00a77Search: \u00a7e" + searchQuery : "\u00a77Use buttons below to sell/search."));

        List<AuctionListing> listings = ad.getFilteredPage(searchQuery, sortMode, page);
        for (int i = 0; i < listings.size() && i < ITEM_SLOTS.length; i++) {
            AuctionListing l = listings.get(i);
            inv.setInventorySlotContents(ITEM_SLOTS[i], priceTagged(
                    addLore(l.getItemStack(), "",
                            "\u00a78--------------------",
                            "\u00a76Price: \u00a7f" + String.format("%,d", l.getPrice()) + " coins",
                            "\u00a7e> Click to buy"),
                    l.getPrice()));
        }

        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7a\u00ab Prev Page", ""));
        if (page < totalPages) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7aNext Page \u00bb", ""));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                "\u00a7fPage " + page + "/" + totalPages, ""));

        inv.setInventorySlotContents(SLOT_ACTION_1, createButton(new ItemStack(Items.WRITABLE_BOOK),
                "\u00a7eMy Listings", ""));

        inv.setInventorySlotContents(SLOT_ACTION_2, createButton(new ItemStack(Items.NAME_TAG),
                "\u00a7a\u00a7lSell Item",
                "\u00a77Hold an item and click!",
                "\u00a77A sign will appear to",
                "\u00a77enter your price."));

        if (hasSearch) {
            inv.setInventorySlotContents(SLOT_ACTION_3, createButton(new ItemStack(Blocks.BARRIER),
                    "\u00a7c\u00a7lClear Search",
                    "\u00a77Currently searching:",
                    "\u00a7e" + searchQuery));
        } else {
            inv.setInventorySlotContents(SLOT_ACTION_3, createButton(new ItemStack(Items.COMPASS),
                    "\u00a7b\u00a7lSearch",
                    "\u00a77Click to search items",
                    "\u00a77A sign will appear to",
                    "\u00a77type your search."));
        }

        inv.setInventorySlotContents(SLOT_ACTION_4, createButton(new ItemStack(Blocks.HOPPER),
                "\u00a7d\u00a7lSort: \u00a7f" + sortMode.getDisplayName(),
                "\u00a77Click to cycle sort mode"));

        int ec = ad.getExpiredItemCount(player.getUniqueID());
        inv.setInventorySlotContents(SLOT_ACTION_5, createButton(new ItemStack(Blocks.CHEST),
                ec > 0 ? "\u00a7cExpired (" + ec + ")" : "\u00a78Expired (0)", ""));

        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        inv.setInventorySlotContents(48, createButton(new ItemStack(Items.GOLD_NUGGET),
                "\u00a76Balance",
                "\u00a76Coins: \u00a7f" + String.format("%,d", cd.getCoins(player.getUniqueID())),
                "\u00a7bGems: \u00a7f" + String.format("%,d", cd.getGems(player.getUniqueID()))));

        final int pg = page;
        final int tp = totalPages;
        final String sq = searchQuery;
        final SortMode sm = sortMode;
        GuiState st = new GuiState(ViewType.AUCTION_MAIN);
        st.currentPage = pg;
        st.searchQuery = sq;
        st.sortMode = sm;
        openGui(player, inv, (p, s, c) -> onMainClick(p, s, pg, tp, sq, sm), st);
    }

    private static void onMainClick(EntityPlayerMP p, int s, int pg, int tp,
                                     String searchQuery, SortMode sortMode) {

        if (s == SLOT_PREV && pg > 1) { openMainView(p, pg - 1, searchQuery, sortMode); return; }
        if (s == SLOT_NEXT && pg < tp) { openMainView(p, pg + 1, searchQuery, sortMode); return; }

        if (s == SLOT_ACTION_1) { openMyListings(p); return; }

        if (s == SLOT_ACTION_2) { handleSellClick(p); return; }

        if (s == SLOT_ACTION_3) {
            if (searchQuery != null && !searchQuery.isEmpty()) {

                openMainView(p, 1, null, sortMode);
            } else {

                handleSearchClick(p, sortMode);
            }
            return;
        }

        if (s == SLOT_ACTION_4) {
            SortMode nextSort = sortMode.next();
            openMainView(p, 1, searchQuery, nextSort);
            return;
        }

        if (s == SLOT_ACTION_5) { claimExpired(p); return; }

        int idx = itemIndex(s);
        if (idx >= 0) {
            AuctionData ad = AuctionData.get(p.getServer().getWorld(0));
            List<AuctionListing> ls = ad.getFilteredPage(searchQuery, sortMode, pg);
            if (idx < ls.size()) openConfirmBuy(p, ls.get(idx).getId(), pg, searchQuery, sortMode);
        }
    }

    private static void handleSellClick(EntityPlayerMP player) {
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            msg(player, TextFormatting.RED, "Hold an item in your main hand to sell it!");
            return;
        }

        msg(player, TextFormatting.YELLOW, "Type your price on the sign and click Done!");

        SignInputHandler.openSignInput(player, (p, text) -> {
            System.out.println("[DEBUG-DREGORA] handleSellClick callback received text: '" + text + "'");
            long price = parseShortNumber(text);
            System.out.println("[DEBUG-DREGORA] Parsed price: " + price);
            if (price <= 0) {
                System.out.println("[DEBUG-DREGORA] Price <= 0. Cancelling.");
                msg(p, TextFormatting.RED, "Invalid price. Cancelled. (Try: 5000, 5k, 1.5m)");
                openMainView(p, 1);
                return;
            }

            if (AuctionHouseMod.getAuctionConfig() != null) {
                if (price < AuctionHouseMod.getAuctionConfig().getMinSellPrice()) {
                    msg(p, TextFormatting.RED, "Minimum price is " + AuctionHouseMod.getAuctionConfig().getMinSellPrice() + " coins.");
                    openMainView(p, 1);
                    return;
                }
                if (price > AuctionHouseMod.getAuctionConfig().getMaxSellPrice()) {
                    msg(p, TextFormatting.RED, "Maximum price is " + String.format("%,d", AuctionHouseMod.getAuctionConfig().getMaxSellPrice()) + " coins.");
                    openMainView(p, 1);
                    return;
                }
            }

            ItemStack currentHeld = p.getHeldItemMainhand();
            if (currentHeld.isEmpty()) {
                msg(p, TextFormatting.RED, "You're no longer holding an item!");
                openMainView(p, 1);
                return;
            }

            AuctionData ad = AuctionData.get(p.getServer().getWorld(0));
            String error = ad.addListing(p.getUniqueID(), p.getName(), currentHeld, price);
            if (error != null) {
                msg(p, TextFormatting.RED, error);
                openMainView(p, 1);
                return;
            }

            String itemName = currentHeld.getDisplayName();
            int count = currentHeld.getCount();
            p.inventory.setInventorySlotContents(p.inventory.currentItem, ItemStack.EMPTY);

            long duration = ad.getAuctionDurationHours();
            msg(p, TextFormatting.GREEN, "Listed " + TextFormatting.WHITE + count + "x " + itemName
                    + TextFormatting.GREEN + " for " + TextFormatting.GOLD + String.format("%,d", price) + " coins"
                    + TextFormatting.GREEN + "! Expires in " + duration + "h.");

            openMainView(p, 1);
        }, "Enter Price", "^^^^^^^^^^^", "", "");
    }

    private static void handleSearchClick(EntityPlayerMP player, SortMode sortMode) {
        msg(player, TextFormatting.YELLOW, "Type your search on the sign and click Done!");

        SignInputHandler.openSignInput(player, (p, text) -> {
            if (text.isEmpty()) {
                openMainView(p, 1, null, sortMode);
            } else {
                openMainView(p, 1, text, sortMode);
            }
        }, "", "", "", "");
    }

    public static void openConfirmBuy(EntityPlayerMP player, UUID lid, int retPage,
                                       String searchQuery, SortMode sortMode) {
        AuctionData ad = AuctionData.get(player.getServer().getWorld(0));
        AuctionListing l = ad.getListingById(lid);
        if (l == null) { msg(player, TextFormatting.RED, "Listing no longer exists."); openMainView(player, retPage, searchQuery, sortMode); return; }
        if (l.getSellerUUID().equals(player.getUniqueID())) { msg(player, TextFormatting.RED, "Can't buy your own listing!"); openMainView(player, retPage, searchQuery, sortMode); return; }
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        long bal = cd.getCoins(player.getUniqueID());
        boolean afford = bal >= l.getPrice();
        InventoryBasic inv = new InventoryBasic("\u00a7e\u00a7lConfirm Purchase", true, 54);
        fillBorder(inv);
        inv.setInventorySlotContents(22, addLore(l.getItemStack(), "",
                "\u00a76Price: \u00a7f" + String.format("%,d", l.getPrice()) + " coins",
                "\u00a77Seller: \u00a7f" + l.getSellerName()));
        
        inv.setInventorySlotContents(13, createButton(new ItemStack(Items.PAPER),
                "\u00a7e\u00a7lPrice",
                "\u00a76" + String.format("%,d", l.getPrice()) + " coins"));

        inv.setInventorySlotContents(31, createButton(new ItemStack(Items.GOLD_NUGGET),
                "\u00a76Balance: \u00a7f" + String.format("%,d", bal),
                afford ? "\u00a7aYou can afford this!" : "\u00a7cNot enough coins!"));
        if (afford) {
            inv.setInventorySlotContents(29, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lCONFIRM", "\u00a77Buy for \u00a76" + String.format("%,d", l.getPrice())));
            inv.setInventorySlotContents(20, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lCONFIRM", ""));
        }
        inv.setInventorySlotContents(33, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lCANCEL", ""));
        inv.setInventorySlotContents(24, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lCANCEL", ""));
        GuiState st = new GuiState(ViewType.AUCTION_CONFIRM_BUY);
        st.selectedListingId = lid; st.currentPage = retPage;
        st.searchQuery = searchQuery; st.sortMode = sortMode;
        openGui(player, inv, (p, si, c) -> {
            if ((si == 29 || si == 20) && afford) doPurchase(p, lid, retPage, searchQuery, sortMode);
            else if (si == 33 || si == 24) openMainView(p, retPage, searchQuery, sortMode);
        }, st);
    }

    private static void doPurchase(EntityPlayerMP player, UUID lid, int retPage,
                                    String searchQuery, SortMode sortMode) {
        AuctionData ad = AuctionData.get(player.getServer().getWorld(0));
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        AuctionListing l = ad.getListingById(lid);
        if (l == null) { msg(player, TextFormatting.RED, "Already sold or expired."); openMainView(player, retPage, searchQuery, sortMode); return; }
        if (!cd.removeCoins(player.getUniqueID(), l.getPrice())) { msg(player, TextFormatting.RED, "Not enough coins!"); openMainView(player, retPage, searchQuery, sortMode); return; }
        AuctionListing rm = ad.removeListing(lid);
        if (rm == null) { cd.addCoins(player.getUniqueID(), l.getPrice()); msg(player, TextFormatting.RED, "Failed. Refunded."); openMainView(player, retPage, searchQuery, sortMode); return; }
        ItemStack item = rm.getItemStack();
        if (!player.inventory.addItemStackToInventory(item)) player.dropItem(item, false);
        cd.addCoins(rm.getSellerUUID(), rm.getPrice());
        ScoreboardHelper.updateScores(player, cd.getCoins(player.getUniqueID()), cd.getGems(player.getUniqueID()));
        msg(player, TextFormatting.GREEN, "Purchased " + rm.getSafeDisplayName() + " for " + String.format("%,d", rm.getPrice()) + " coins!");
        EntityPlayerMP seller = player.getServer().getPlayerList().getPlayerByUUID(rm.getSellerUUID());
        if (seller != null) {
            msg(seller, TextFormatting.GREEN, player.getName() + " bought your " + rm.getSafeDisplayName() + " for " + String.format("%,d", rm.getPrice()) + " coins!");
            ScoreboardHelper.updateScores(seller, cd.getCoins(seller.getUniqueID()), cd.getGems(seller.getUniqueID()));
        }
        openMainView(player, retPage, searchQuery, sortMode);
    }

    public static void openMyListings(EntityPlayerMP player) {
        openMyListings(player, 1);
    }

    public static void openMyListings(EntityPlayerMP player, int page) {
        AuctionData ad = AuctionData.get(player.getServer().getWorld(0));
        List<AuctionListing> ls = ad.getListingsByPlayer(player.getUniqueID());

        ls.sort(java.util.Comparator.comparingLong(AuctionListing::getPrice).reversed());

        int totalPages = Math.max(1, (int) Math.ceil((double) ls.size() / ITEM_SLOTS.length));
        page = Math.max(1, Math.min(page, totalPages));
        int startIdx = (page - 1) * ITEM_SLOTS.length;
        List<AuctionListing> pageLs = ls.subList(startIdx, Math.min(startIdx + ITEM_SLOTS.length, ls.size()));

        InventoryBasic inv = new InventoryBasic("\u00a7e\u00a7lMy Listings", true, 54);
        fillBorder(inv);
        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.WRITABLE_BOOK),
                "\u00a7e\u00a7lYour Listings (" + ls.size() + ")", "\u00a7cClick item to cancel"));

        List<UUID> pageIds = new ArrayList<>();
        for (AuctionListing l : pageLs) pageIds.add(l.getId());

        for (int i = 0; i < pageLs.size(); i++) {
            AuctionListing l = pageLs.get(i);
            inv.setInventorySlotContents(ITEM_SLOTS[i], addLore(l.getItemStack(), "",
                    "\u00a76Price: \u00a7f" + String.format("%,d", l.getPrice()) + " coins",
                    "\u00a77Time: \u00a7f" + l.getTimeRemaining(),
                    "\u00a7c> Click to cancel"));
        }

        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7a\u00ab Prev Page", ""));
        else inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00ab Back", ""));
        if (page < totalPages) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7aNext Page \u00bb", ""));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                "\u00a7fPage " + page + "/" + totalPages, ""));

        final int pg = page, tp = totalPages;
        openGui(player, inv, (p, si, c) -> {
            if (si == SLOT_PREV && pg <= 1) { openMainView(p, 1); return; }
            if (si == SLOT_PREV && pg > 1)  { openMyListings(p, pg - 1); return; }
            if (si == SLOT_NEXT && pg < tp) { openMyListings(p, pg + 1); return; }
            int idx = itemIndex(si);
            if (idx >= 0 && idx < pageIds.size()) {
                AuctionListing rem = ad.removeListing(pageIds.get(idx));
                if (rem != null) {
                    ItemStack it = rem.getItemStack();
                    if (!p.inventory.addItemStackToInventory(it)) p.dropItem(it, false);
                    msg(p, TextFormatting.YELLOW, "Cancelled: " + rem.getSafeDisplayName());
                }
                openMyListings(p, pg);
            }
        }, new GuiState(ViewType.AUCTION_MY_LISTINGS));
    }

    private static void claimExpired(EntityPlayerMP p) {
        AuctionData ad = AuctionData.get(p.getServer().getWorld(0));
        List<ItemStack> items = ad.claimExpired(p.getUniqueID());
        if (items.isEmpty()) { msg(p, TextFormatting.GRAY, "No expired items."); return; }
        for (ItemStack it : items) if (!p.inventory.addItemStackToInventory(it)) p.dropItem(it, false);
        msg(p, TextFormatting.GREEN, "Claimed " + items.size() + " expired item(s)!");
        openMainView(p, 1);
    }

    static int itemIndex(int slot) {
        for (int i = 0; i < ITEM_SLOTS.length; i++) if (ITEM_SLOTS[i] == slot) return i;
        return -1;
    }

    static void msg(EntityPlayerMP p, TextFormatting c, String m) {
        p.sendMessage(new TextComponentString(c + m));
    }

    /**
     * Injects the price as a gold prefix into the item's display name.
     * This is a guaranteed fallback for modded items that generate their entire
     * tooltip client-side (e.g. Parasites weapons, Varied Commodities, custom potions)
     * and ignore display.Lore NBT that we inject server-side.
     *
     * Result: "\u00a76[1,234c] \u00a7rOriginal Item Name"
     */
    public static ItemStack priceTagged(ItemStack stack, long price) {
        ItemStack copy = stack.copy();
        String formattedPrice = formatShortNumber(price);
        String originalName = copy.hasDisplayName() ? copy.getDisplayName() : copy.getItem().getItemStackDisplayName(copy);
        copy.setStackDisplayName("\u00a76[" + formattedPrice + "] \u00a7r" + originalName);
        return copy;
    }

    /** Formats a coin amount as a compact string: 1234 -> 1.2k, 1500000 -> 1.5m, etc. */
    public static String formatShortNumber(long value) {
        if (value >= 1_000_000_000L) return String.format("%.1fb", value / 1_000_000_000.0);
        if (value >= 1_000_000L)     return String.format("%.1fm", value / 1_000_000.0);
        if (value >= 1_000L)         return String.format("%.1fk", value / 1_000.0);
        return String.valueOf(value);
    }

    public static long parseShortNumber(String raw) {
        if (raw == null) return -1;
        String s = raw.trim().toLowerCase().replaceAll("[^0-9km.b]", "");
        if (s.isEmpty()) return -1;
        try {
            long multiplier = 1;
            if (s.endsWith("k")) { s = s.substring(0, s.length() - 1); multiplier = 1_000L; }
            else if (s.endsWith("m")) { s = s.substring(0, s.length() - 1); multiplier = 1_000_000L; }
            else if (s.endsWith("b")) { s = s.substring(0, s.length() - 1); multiplier = 1_000_000_000L; }
            if (s.isEmpty()) return -1;
            double val = Double.parseDouble(s);
            return (long)(val * multiplier);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void openShopMain(EntityPlayerMP player, int page) {
        ShopManager sm = AuctionHouseMod.getShopManager();
        int tp = sm.getTotalPages();
        page = Math.max(1, Math.min(page, tp));
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        InventoryBasic inv = new InventoryBasic("\u00a7b\u00a7lGem Shop", true, 54);
        fillBorder(inv);
        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.EMERALD),
                "\u00a7b\u00a7lGem Shop",
                "\u00a77Spend gems on rare items!",
                "\u00a77Items: \u00a7f" + sm.getTotalItems()));
        List<ShopManager.ShopItem> items = sm.getItems(page);
        int startIdx = (page - 1) * ShopManager.PAGE_SIZE;
        for (int i = 0; i < items.size() && i < ITEM_SLOTS.length; i++) {
            ShopManager.ShopItem si = items.get(i);
            inv.setInventorySlotContents(ITEM_SLOTS[i], addLore(si.getItemStack(), "",
                    "\u00a78--------------------",
                    "\u00a7bPrice: \u00a7f" + si.getPrice() + " gems",
                    "\u00a77Stock: \u00a7f" + si.getStockDisplay(),
                    si.getDescription().isEmpty() ? "" : "\u00a77" + si.getDescription(),
                    "\u00a7e> Click to buy"));
        }
        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7a\u00ab Prev", ""));
        if (page < tp) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7aNext \u00bb", ""));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                "\u00a7fPage " + page + "/" + tp, ""));
        inv.setInventorySlotContents(SLOT_ACTION_5, createButton(new ItemStack(Items.GOLD_NUGGET),
                "\u00a7bGem Balance",
                "\u00a7bGems: \u00a7f" + String.format("%,d", cd.getGems(player.getUniqueID()))));
        final int pg = page, tpf = tp, si2 = startIdx;
        openGui(player, inv, (p, sl, c) -> onShopMainClick(p, sl, pg, tpf, si2), new GuiState(ViewType.SHOP_MAIN));
    }

    private static void onShopMainClick(EntityPlayerMP p, int sl, int pg, int tp, int startIdx) {
        if (sl == SLOT_PREV && pg > 1) { openShopMain(p, pg - 1); return; }
        if (sl == SLOT_NEXT && pg < tp) { openShopMain(p, pg + 1); return; }
        int idx = itemIndex(sl);
        if (idx >= 0) {
            int shopIdx = startIdx + idx;
            ShopManager sm = AuctionHouseMod.getShopManager();
            if (sm.getItem(shopIdx) != null) openConfirmShopBuy(p, shopIdx, pg);
        }
    }

    public static void openConfirmShopBuy(EntityPlayerMP player, int shopIdx, int retPage) {
        ShopManager sm = AuctionHouseMod.getShopManager();
        ShopManager.ShopItem item = sm.getItem(shopIdx);
        if (item == null) { msg(player, TextFormatting.RED, "Invalid item."); openShopMain(player, retPage); return; }
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        long bal = cd.getGems(player.getUniqueID());
        boolean afford = bal >= item.getPrice();
        InventoryBasic inv = new InventoryBasic("\u00a7e\u00a7lConfirm Purchase", true, 54);
        fillBorder(inv);
        inv.setInventorySlotContents(22, addLore(item.getItemStack(), "",
                "\u00a7bPrice: \u00a7f" + item.getPrice() + " gems",
                "\u00a77Stock: \u00a7f" + item.getStockDisplay()));
        inv.setInventorySlotContents(31, createButton(new ItemStack(Items.EMERALD),
                "\u00a7bGems: \u00a7f" + String.format("%,d", bal),
                afford ? "\u00a7aYou can afford this!" : "\u00a7cNot enough gems!"));
        if (afford) {
            inv.setInventorySlotContents(29, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lCONFIRM", "\u00a77Cost: \u00a7b" + item.getPrice() + " gems"));
            inv.setInventorySlotContents(20, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lCONFIRM", ""));
        }
        inv.setInventorySlotContents(33, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lCANCEL", ""));
        inv.setInventorySlotContents(24, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lCANCEL", ""));
        GuiState st = new GuiState(ViewType.SHOP_CONFIRM_BUY);
        st.selectedShopIndex = shopIdx; st.currentPage = retPage;
        openGui(player, inv, (p, si, c) -> {
            if ((si == 29 || si == 20) && afford) doShopPurchase(p, shopIdx, retPage);
            else if (si == 33 || si == 24) openShopMain(p, retPage);
        }, st);
    }

    private static void doShopPurchase(EntityPlayerMP player, int shopIdx, int retPage) {
        ShopManager sm = AuctionHouseMod.getShopManager();
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        String err = sm.buyItem(player, shopIdx, cd);
        if (err != null) { msg(player, TextFormatting.RED, err); openShopMain(player, retPage); return; }
        ShopManager.ShopItem item = sm.getItem(shopIdx);
        ScoreboardHelper.updateScores(player, cd.getCoins(player.getUniqueID()), cd.getGems(player.getUniqueID()));
        String name = item != null ? item.getItemStack().getDisplayName() : "item";
        if (name.equalsIgnoreCase("Air") && item != null) {
            net.minecraft.util.ResourceLocation rn = item.getItemStack().getItem().getRegistryName();
            name = rn != null ? rn.toString() : "item";
        }
        msg(player, TextFormatting.GREEN, "Purchased " + name + "!");
        openShopMain(player, retPage);
    }

    public static void openBrowseOrders(EntityPlayerMP player, int page, String searchQuery, SortMode sortMode) {
        OrderData od = OrderData.get(player.getServer().getWorld(0));
        boolean hasSearch = searchQuery != null && !searchQuery.isEmpty();
        int totalPages = od.getFilteredTotalPages(searchQuery, sortMode);
        page = Math.max(1, Math.min(page, totalPages));
        int totalOrders = od.getFilteredTotalOrders(searchQuery, sortMode);

        InventoryBasic inv = new InventoryBasic(hasSearch ? "\u00a7a\u00a7lOrders \u00a7e\u00a7l\u27a4 " + searchQuery
                          : "\u00a7a\u00a7lBuy Orders", true, 54);
        fillBorder(inv);

        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.EMERALD),
                "\u00a7a\u00a7lBuy Orders",
                "\u00a77Active orders: \u00a7f" + totalOrders,
                "\u00a77Fill orders to earn coins!",
                hasSearch ? "\u00a77Search: \u00a7e" + searchQuery : ""));

        List<BuyOrder> orders = od.getFilteredPage(searchQuery, sortMode, page);
        for (int i = 0; i < orders.size() && i < ITEM_SLOTS.length; i++) {
            BuyOrder o = orders.get(i);
            int pct = o.getPercentComplete();
            String pctColor = pct < 50 ? "\u00a7a" : pct < 80 ? "\u00a7e" : "\u00a7c";
            inv.setInventorySlotContents(ITEM_SLOTS[i], addLore(priceTagged(o.getSampleItemStack(), o.getPricePerItem()), "",
                    "\u00a78--------------------",
                    "\u00a7aQuantity: \u00a7f" + o.getProgress(),
                    pctColor + pct + "% filled",
                    "\u00a76Price: \u00a7f" + String.format("%,d", o.getPricePerItem()) + " coins/item",
                    "\u00a76Total Value: \u00a7f" + String.format("%,d", (long) o.getRemaining() * o.getPricePerItem()) + " coins",
                    "\u00a7e> Click to fill"));
        }

        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7a\u00ab Prev Page", ""));
        if (page < totalPages) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7aNext Page \u00bb", ""));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                "\u00a7fPage " + page + "/" + totalPages, ""));

        inv.setInventorySlotContents(SLOT_ACTION_1, createButton(new ItemStack(Items.WRITABLE_BOOK),
                "\u00a7eMy Orders", ""));

        inv.setInventorySlotContents(SLOT_ACTION_2, createButton(new ItemStack(Items.NAME_TAG),
                "\u00a7a\u00a7lCreate Order",
                "\u00a77Hold the item you want",
                "\u00a77to order and click!"));

        if (hasSearch) {
            inv.setInventorySlotContents(SLOT_ACTION_3, createButton(new ItemStack(Blocks.BARRIER),
                    "\u00a7c\u00a7lClear Search", "\u00a77Searching: \u00a7e" + searchQuery));
        } else {
            inv.setInventorySlotContents(SLOT_ACTION_3, createButton(new ItemStack(Items.COMPASS),
                    "\u00a7b\u00a7lSearch", "\u00a77Click to search orders"));
        }

        inv.setInventorySlotContents(SLOT_ACTION_4, createButton(new ItemStack(Blocks.HOPPER),
                "\u00a7d\u00a7lSort: \u00a7f" + sortMode.getDisplayName(), "\u00a77Click to cycle"));

        int cc = od.getCollectionCount(player.getUniqueID());
        inv.setInventorySlotContents(SLOT_ACTION_5, createButton(new ItemStack(Blocks.CHEST),
                cc > 0 ? "\u00a7a\u00a7lCollect (" + cc + ")" : "\u00a78Collection (0)",
                cc > 0 ? "\u00a77Click to collect items!" : ""));

        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        inv.setInventorySlotContents(48, createButton(new ItemStack(Items.GOLD_NUGGET),
                "\u00a76Balance",
                "\u00a76Coins: \u00a7f" + String.format("%,d", cd.getCoins(player.getUniqueID()))));

        final int pg = page, tp = totalPages;
        final String sq = searchQuery;
        final SortMode sm = sortMode;
        GuiState st = new GuiState(ViewType.ORDERS_MAIN);
        st.currentPage = pg; st.searchQuery = sq; st.sortMode = sm;
        openGui(player, inv, (p, s, c) -> onBrowseOrdersClick(p, s, pg, tp, sq, sm), st);
    }

    private static void onBrowseOrdersClick(EntityPlayerMP p, int s, int pg, int tp,
                                       String sq, SortMode sm) {
        if (s == SLOT_PREV && pg > 1) { openBrowseOrders(p, pg - 1, sq, sm); return; }
        if (s == SLOT_NEXT && pg < tp) { openBrowseOrders(p, pg + 1, sq, sm); return; }
        if (s == SLOT_ACTION_1) { openMyOrders(p); return; }
        if (s == SLOT_ACTION_2) { handleCreateOrderClick(p); return; }
        if (s == SLOT_ACTION_3) {
            if (sq != null && !sq.isEmpty()) openBrowseOrders(p, 1, null, sm);
            else handleOrderSearchClick(p, sm);
            return;
        }
        if (s == SLOT_ACTION_4) { openBrowseOrders(p, 1, sq, sm.next()); return; }
        if (s == SLOT_ACTION_5) { handleOrdersCollect(p); return; }

        int idx = itemIndex(s);
        if (idx >= 0) {
            OrderData od = OrderData.get(p.getServer().getWorld(0));
            List<BuyOrder> orders = od.getFilteredPage(sq, sm, pg);
            if (idx < orders.size()) openFillOrderView(p, orders.get(idx).getId());
        }
    }

    private static void handleOrderSearchClick(EntityPlayerMP player, SortMode sortMode) {
        msg(player, TextFormatting.YELLOW, "Type your search on the sign and click Done!");
        SignInputHandler.openSignInput(player, (p, text) -> {
            openBrowseOrders(p, 1, text.isEmpty() ? null : text, sortMode);
        }, "", "", "", "");
    }

    private static void handleCreateOrderClick(EntityPlayerMP player) {
        System.out.println("[DEBUG-DREGORA] handleCreateOrderClick called for player " + player.getName());
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            System.out.println("[DEBUG-DREGORA] Player is not holding an item.");
            msg(player, TextFormatting.RED, "Hold the item you want to order in your main hand!");
            return;
        }

        System.out.println("[DEBUG-DREGORA] Opening first sign for quantity...");
        msg(player, TextFormatting.YELLOW, "Enter the QUANTITY you need on the sign!");
        SignInputHandler.openSignInput(player, (p, qtyText) -> {
            System.out.println("[DEBUG-DREGORA] First sign callback (Quantity). Text: '" + qtyText + "'");
            long qtyLong = parseShortNumber(qtyText);
            System.out.println("[DEBUG-DREGORA] Parsed quantity: " + qtyLong);
            if (qtyLong <= 0) {
                msg(p, TextFormatting.RED, "Invalid quantity. Cancelled. (Try: 64, 1k, 2.5k)");
                openBrowseOrders(p, 1, null, SortMode.PRICE_HIGH);
                return;
            }
            if (qtyLong > Integer.MAX_VALUE) {
                msg(p, TextFormatting.RED, "Quantity too large. Cancelled.");
                openBrowseOrders(p, 1, null, SortMode.PRICE_HIGH);
                return;
            }
            int quantity = (int) qtyLong;

            System.out.println("[DEBUG-DREGORA] Opening second sign for price...");
            msg(p, TextFormatting.YELLOW, "Now enter the PRICE PER ITEM on the sign!");
            SignInputHandler.openSignInput(p, (p2, priceText) -> {
                System.out.println("[DEBUG-DREGORA] Second sign callback (Price). Text: '" + priceText + "'");
                long pricePerItem = parseShortNumber(priceText);
                System.out.println("[DEBUG-DREGORA] Parsed price: " + pricePerItem);
                if (pricePerItem <= 0) {
                    msg(p2, TextFormatting.RED, "Invalid price. Cancelled. (Try: 500, 1k, 2.5m)");
                    openBrowseOrders(p2, 1, null, SortMode.PRICE_HIGH);
                    return;
                }
                System.out.println("[DEBUG-DREGORA] Opening confirm order GUI...");
                openConfirmCreateOrder(p2, held.copy(), quantity, pricePerItem);
            }, "Enter Price", "^^^^^^^^^^^", "", "");
        }, "Quantity", "^^^^^^^^^^^", "", "");
    }

    private static void openConfirmCreateOrder(EntityPlayerMP player, ItemStack sampleItem,
                                           int quantity, long pricePerItem) {
        System.out.println("[DEBUG-DREGORA] openConfirmCreateOrder called. qty=" + quantity + ", price=" + pricePerItem);
        long totalCost = (long) quantity * pricePerItem;
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        long bal = cd.getCoins(player.getUniqueID());
        boolean afford = bal >= totalCost;
        System.out.println("[DEBUG-DREGORA] Player balance=" + bal + ", totalCost=" + totalCost + ", afford=" + afford);
        InventoryBasic inv = new InventoryBasic("\u00a7e\u00a7lConfirm Order", true, 54);
        fillBorder(inv);
        ItemStack display = sampleItem.copy();
        display.setCount(1);
        inv.setInventorySlotContents(13, addLore(display, "",
                "\u00a78--------------------",
                "\u00a7aQuantity: \u00a7f" + String.format("%,d", quantity),
                "\u00a76Price/item: \u00a7f" + String.format("%,d", pricePerItem) + " coins",
                "\u00a76Total Cost: \u00a7f" + String.format("%,d", totalCost) + " coins"));
        inv.setInventorySlotContents(31, createButton(new ItemStack(Items.GOLD_NUGGET),
                "\u00a76Balance: \u00a7f" + String.format("%,d", bal),
                afford ? "\u00a7aYou can afford this!" : "\u00a7cNot enough coins!",
                afford ? "" : "\u00a7cNeed: " + String.format("%,d", totalCost)));
        if (afford) {
            inv.setInventorySlotContents(29, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lCONFIRM ORDER", "\u00a77Escrow: \u00a76" + String.format("%,d", totalCost) + " coins"));
            inv.setInventorySlotContents(20, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lCONFIRM", ""));
        }
        inv.setInventorySlotContents(33, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lCANCEL", ""));
        inv.setInventorySlotContents(24, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lCANCEL", ""));
        GuiState st = new GuiState(ViewType.ORDERS_CREATE);
        openGui(player, inv, (p, si, c) -> {
            System.out.println("[DEBUG-DREGORA] Confirm Create Order click: slot=" + si + ", afford=" + afford);
            if ((si == 29 || si == 20) && afford) doCreateOrder(p, sampleItem, quantity, pricePerItem);
            else if (si == 33 || si == 24) openBrowseOrders(p, 1, null, SortMode.PRICE_HIGH);
        }, st);
    }

    private static void doCreateOrder(EntityPlayerMP player, ItemStack sampleItem,
                                       int quantity, long pricePerItem) {
        OrderData od = OrderData.get(player.getServer().getWorld(0));
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        String error = od.createOrder(player.getUniqueID(), player.getName(),
                sampleItem, quantity, pricePerItem, cd);
        if (error != null) {
            msg(player, TextFormatting.RED, error);
            openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
            return;
        }
        long totalCost = (long) quantity * pricePerItem;
        ScoreboardHelper.updateScores(player, cd.getCoins(player.getUniqueID()), cd.getGems(player.getUniqueID()));
        String itemName = sampleItem.getDisplayName();
        if (itemName.equalsIgnoreCase("Air")) {
            net.minecraft.util.ResourceLocation rn = sampleItem.getItem().getRegistryName();
            itemName = rn != null ? rn.toString() : "item";
        }
        msg(player, TextFormatting.GREEN, "Created order for " + String.format("%,d", quantity)
                + "x " + itemName + " at " + String.format("%,d", pricePerItem)
                + " coins/item! (" + String.format("%,d", totalCost) + " coins escrowed)");
        openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
    }

    public static void openFillOrderView(EntityPlayerMP player, UUID orderId) {
        System.out.println("[DEBUG-DREGORA] openFillOrderView called for orderId=" + orderId);
        OrderData od = OrderData.get(player.getServer().getWorld(0));
        BuyOrder order = od.getOrderById(orderId);
        if (order == null) {
            msg(player, TextFormatting.RED, "Order no longer exists.");
            openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
            return;
        }
        boolean isSelf = order.getBuyerUUID().equals(player.getUniqueID());
        int playerHas = OrderData.countMatchingItems(player, order);
        int canFill = Math.min(playerHas, order.getRemaining());
        long earnings = (long) canFill * order.getPricePerItem();
        System.out.println("[DEBUG-DREGORA] order exists. isSelf=" + isSelf + ", playerHas=" + playerHas + ", canFill=" + canFill);
        InventoryBasic inv = new InventoryBasic("\u00a7e\u00a7lFill Order", true, 54);
        fillBorder(inv);
        inv.setInventorySlotContents(13, addLore(order.getSampleItemStack(), "",
                "\u00a78--------------------",
                "\u00a7aNeeded: \u00a7f" + order.getProgress(),
                "\u00a7aRemaining: \u00a7f" + String.format("%,d", order.getRemaining()),
                "\u00a76Price/item: \u00a7f" + String.format("%,d", order.getPricePerItem()) + " coins"));
        inv.setInventorySlotContents(22, createButton(new ItemStack(Items.PAPER),
                "\u00a7eYour Inventory",
                "\u00a77You have: \u00a7f" + String.format("%,d", playerHas) + " matching items",
                "\u00a77Can fill: \u00a7f" + String.format("%,d", canFill),
                canFill > 0 ? "\u00a76Earnings: \u00a7f" + String.format("%,d", earnings) + " coins" : ""));
        if (!isSelf && canFill > 0) {
            inv.setInventorySlotContents(29, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lFILL ALL (" + String.format("%,d", canFill) + ")",
                    "\u00a77Earn: \u00a76" + String.format("%,d", earnings) + " coins"));
            inv.setInventorySlotContents(20, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lFILL", ""));
        } else if (isSelf) {
            inv.setInventorySlotContents(31, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 1),
                    "\u00a76This is your order", "\u00a77Go to My Orders to cancel"));
        } else {
            inv.setInventorySlotContents(31, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14),
                    "\u00a7cNo matching items!", "\u00a77You need: " + order.getItemDisplayName()));
        }
        inv.setInventorySlotContents(33, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lBACK", ""));
        inv.setInventorySlotContents(24, createButton(new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00a7lBACK", ""));
        GuiState st = new GuiState(ViewType.ORDERS_FILL);
        st.selectedOrderId = orderId;
        openGui(player, inv, (p, si, c) -> {
            System.out.println("[DEBUG-DREGORA] Fill Order click: slot=" + si + ", canFill=" + canFill);
            if ((si == 29 || si == 20) && !isSelf && canFill > 0) doFillOrder(p, orderId, canFill);
            else if (si == 33 || si == 24) openBrowseOrders(p, 1, null, SortMode.PRICE_HIGH);
        }, st);
    }

    private static void doFillOrder(EntityPlayerMP player, UUID orderId, int amount) {
        System.out.println("[DEBUG-DREGORA] doFillOrder called. amount=" + amount);
        OrderData od = OrderData.get(player.getServer().getWorld(0));
        CurrencyData cd = CurrencyData.get(player.getServer().getWorld(0));
        BuyOrder order = od.getOrderById(orderId);
        if (order == null) {
            msg(player, TextFormatting.RED, "Order no longer exists.");
            openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
            return;
        }
        int actualFill = Math.min(amount, order.getRemaining());
        int playerHas = OrderData.countMatchingItems(player, order);
        actualFill = Math.min(actualFill, playerHas);
        if (actualFill <= 0) {
            msg(player, TextFormatting.RED, "No items to fill!");
            openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
            return;
        }

        ItemStack sampleItem = ItemStack.EMPTY;
        outer:
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (order.matchesItem(stack)) {
                sampleItem = stack.copy();
                sampleItem.setCount(1);
                break;
            }

            if (OrderData.isShulkerBoxPublic(stack)) {
                net.minecraft.nbt.NBTTagList inner = OrderData.getShulkerItemsPublic(stack);
                for (int j = 0; j < inner.tagCount(); j++) {
                    ItemStack s = new ItemStack(inner.getCompoundTagAt(j));
                    if (!s.isEmpty() && order.matchesItem(s)) {
                        sampleItem = s.copy();
                        sampleItem.setCount(1);
                        break outer;
                    }
                }
            }
        }
        int removed = OrderData.removeMatchingItems(player, order, actualFill);
        if (removed <= 0) {
            msg(player, TextFormatting.RED, "Failed to remove items from inventory.");
            openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
            return;
        }
        String error = od.fillOrder(orderId, player.getUniqueID(), sampleItem, removed, cd, player.getServer().getWorld(0));
        if (error != null) {
            msg(player, TextFormatting.RED, error);
            ItemStack refund = sampleItem.copy();
            refund.setCount(removed);
            if (!player.inventory.addItemStackToInventory(refund)) player.dropItem(refund, false);
            openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
            return;
        }
        long earnings = (long) removed * order.getPricePerItem();
        ScoreboardHelper.updateScores(player, cd.getCoins(player.getUniqueID()), cd.getGems(player.getUniqueID()));
        msg(player, TextFormatting.GREEN, "Filled " + String.format("%,d", removed) + "x "
                + order.getItemDisplayName() + "! Earned " + String.format("%,d", earnings) + " coins!");
        EntityPlayerMP buyer = player.getServer().getPlayerList().getPlayerByUUID(order.getBuyerUUID());
        if (buyer != null) {
            msg(buyer, TextFormatting.GREEN, player.getName() + " filled "
                    + String.format("%,d", removed) + "x " + order.getItemDisplayName()
                    + " of your order! Use /orders to collect.");
            ScoreboardHelper.updateScores(buyer, cd.getCoins(buyer.getUniqueID()), cd.getGems(buyer.getUniqueID()));
        }
        openBrowseOrders(player, 1, null, SortMode.PRICE_HIGH);
    }

    public static void openMyOrders(EntityPlayerMP player) {
        openMyOrders(player, 1);
    }

    public static void openMyOrders(EntityPlayerMP player, int page) {
        OrderData od = OrderData.get(player.getServer().getWorld(0));
        UUID uid = player.getUniqueID();
        List<BuyOrder> orders = od.getOrdersByBuyer(uid);
        List<UUID> collectableIds = od.getCollectionOrderIds(uid);

        int totalPages = Math.max(1, (int) Math.ceil((double) orders.size() / ITEM_SLOTS.length));
        page = Math.max(1, Math.min(page, totalPages));
        int startIdx = (page - 1) * ITEM_SLOTS.length;
        List<BuyOrder> pageOrders = orders.subList(startIdx, Math.min(startIdx + ITEM_SLOTS.length, orders.size()));

        InventoryBasic inv = new InventoryBasic("\u00a7e\u00a7lMy Orders", true, 54);
        fillBorder(inv);

        int totalStacks = od.getCollectionCount(uid);
        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.WRITABLE_BOOK),
                "\u00a7e\u00a7lYour Orders (" + orders.size() + ")",
                totalStacks > 0 ? "\u00a7aItems waiting: \u00a7f" + totalStacks + " stacks" : "\u00a77No items waiting.",
                "\u00a7aClick a filled order to collect items.",
                "\u00a7cClick an active order to cancel & refund."));

        List<UUID> pageIds = new ArrayList<>();
        for (BuyOrder o : pageOrders) pageIds.add(o.getId());

        for (int i = 0; i < pageOrders.size(); i++) {
            BuyOrder o = pageOrders.get(i);
            boolean hasStash = collectableIds.contains(o.getId());
            int stashCount = hasStash ? od.getCollectionStashForOrder(uid, o.getId()).size() : 0;

            String statusLine;
            String actionLine;
            if (hasStash) {
                statusLine = "\u00a7a\u00a7lReady! (" + stashCount + " stacks waiting)";
                actionLine = "\u00a7a\u27a4 Click to open collection";
            } else if (o.isComplete()) {
                statusLine = "\u00a7a\u2714 Complete";
                actionLine = "";
            } else if (o.isExpired()) {
                statusLine = "\u00a7c\u2716 Expired";
                actionLine = "";
            } else {
                statusLine = "\u00a77In progress...";
                actionLine = "\u00a7c\u27a4 Click to cancel & refund";
            }

            inv.setInventorySlotContents(ITEM_SLOTS[i], addLore(priceTagged(o.getSampleItemStack(), o.getPricePerItem()), "",
                    "\u00a78--------------------",
                    "\u00a7aProgress: \u00a7f" + o.getProgress(),
                    "\u00a76Price/item: \u00a7f" + String.format("%,d", o.getPricePerItem()) + " coins",
                    "\u00a76Escrow left: \u00a7f" + String.format("%,d", o.getRemainingEscrow()) + " coins",
                    statusLine,
                    actionLine));
        }

        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7a\u00ab Prev Page", ""));
        else inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00ab Back", ""));
        if (page < totalPages) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7aNext Page \u00bb", ""));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                "\u00a7fPage " + page + "/" + totalPages, ""));

        final int pg = page, tp = totalPages;
        openGui(player, inv, (p, si, c) -> {
            if (si == SLOT_PREV && pg <= 1) { openBrowseOrders(p, 1, null, SortMode.PRICE_HIGH); return; }
            if (si == SLOT_PREV && pg > 1)  { openMyOrders(p, pg - 1); return; }
            if (si == SLOT_NEXT && pg < tp) { openMyOrders(p, pg + 1); return; }

            int idx = itemIndex(si);
            if (idx < 0 || idx >= pageIds.size()) return;

            UUID oid = pageIds.get(idx);
            OrderData od2 = OrderData.get(p.getServer().getWorld(0));
            UUID uid2 = p.getUniqueID();
            boolean hasStash2 = od2.getCollectionOrderIds(uid2).contains(oid);
            BuyOrder order = od2.getOrderById(oid);

            if (hasStash2) {
                openOrderCollection(p, oid, 1);
            } else if (order != null && !order.isComplete() && !order.isExpired()) {
                CurrencyData cd = CurrencyData.get(p.getServer().getWorld(0));
                BuyOrder cancelled = od2.cancelOrder(oid, uid2, cd);
                if (cancelled != null) {
                    ScoreboardHelper.updateScores(p, cd.getCoins(uid2), cd.getGems(uid2));
                    msg(p, TextFormatting.YELLOW, "Cancelled order for " + cancelled.getItemDisplayName()
                            + ". Refunded " + String.format("%,d", cancelled.getRemainingEscrow()) + " coins.");
                }
                openMyOrders(p, pg);
            } else {
                openMyOrders(p, pg);
            }
        }, new GuiState(ViewType.ORDERS_MY_ORDERS));
    }

    public static void openOrderCollection(EntityPlayerMP player, UUID orderId, int page) {
        OrderData od = OrderData.get(player.getServer().getWorld(0));
        UUID uid = player.getUniqueID();
        List<ItemStack> stash = od.getCollectionStashForOrder(uid, orderId);

        if (stash.isEmpty()) {
            msg(player, TextFormatting.GRAY, "No items to collect from this order.");
            openMyOrders(player);
            return;
        }

        BuyOrder order = od.getOrderById(orderId);
        String orderName = order != null ? order.getItemDisplayName() : "Order";

        int totalItems = stash.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / ITEM_SLOTS.length));
        page = Math.max(1, Math.min(page, totalPages));
        int startIdx = (page - 1) * ITEM_SLOTS.length;

        InventoryBasic inv = new InventoryBasic("\u00a7a\u00a7lCollect: " + orderName, true, 54);
        fillBorder(inv);

        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.EMERALD),
                "\u00a7a\u00a7lCollecting Items",
                "\u00a77Order: \u00a7f" + orderName,
                "\u00a77Stacks waiting: \u00a7f" + totalItems,
                "\u00a7eClick a stack to take it",
                "\u00a7eShift-click to take ALL"));

        for (int i = 0; i < ITEM_SLOTS.length; i++) {
            int stashIdx = startIdx + i;
            if (stashIdx >= totalItems) break;
            ItemStack display = stash.get(stashIdx).copy();
            inv.setInventorySlotContents(ITEM_SLOTS[i], addLore(display,
                    "",
                    "\u00a77Click: take this stack",
                    "\u00a77Shift+click: take ALL"));
        }

        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7a\u00ab Prev Page", ""));
        else inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14), "\u00a7c\u00ab Back", ""));
        if (page < totalPages) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5), "\u00a7aNext Page \u00bb", ""));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                "\u00a7fPage " + page + "/" + totalPages, ""));

        inv.setInventorySlotContents(48, createButton(new ItemStack(Blocks.HOPPER),
                "\u00a7a\u00a7lTake All", "\u00a77Collect every item from this order"));

        final int pg = page;
        final int tp = totalPages;
        GuiState st = new GuiState(ViewType.ORDERS_COLLECTION_ITEMS);
        st.selectedOrderId = orderId;
        st.currentPage = page;

        openGui(player, inv, (p, si, c) -> {
            UUID uid2 = p.getUniqueID();
            OrderData od2 = OrderData.get(p.getServer().getWorld(0));

            if (si == SLOT_PREV && pg <= 1) { openMyOrders(p); return; }
            if (si == SLOT_PREV && pg > 1) { openOrderCollection(p, orderId, pg - 1); return; }
            if (si == SLOT_NEXT && pg < tp) { openOrderCollection(p, orderId, pg + 1); return; }

            if (si == 48) {
                List<ItemStack> all = od2.collectAllFromOrder(uid2, orderId);
                int dropped = 0;
                for (ItemStack it : all) {
                    if (!p.inventory.addItemStackToInventory(it)) { p.dropItem(it, false); dropped++; }
                }
                msg(p, TextFormatting.GREEN, "Collected " + all.size() + " stacks!"
                        + (dropped > 0 ? " \u00a7c(" + dropped + " dropped \u2014 inv full!)" : ""));
                openMyOrders(p);
                return;
            }

            int idx = itemIndex(si);
            if (idx < 0) return;

            List<ItemStack> currentStash = od2.getCollectionStashForOrder(uid2, orderId);
            int realIdx = (pg - 1) * ITEM_SLOTS.length + idx;
            if (realIdx >= currentStash.size()) return;

            if (c == net.minecraft.inventory.ClickType.QUICK_MOVE) {

                List<ItemStack> all = od2.collectAllFromOrder(uid2, orderId);
                int dropped = 0;
                for (ItemStack it : all) {
                    if (!p.inventory.addItemStackToInventory(it)) { p.dropItem(it, false); dropped++; }
                }
                msg(p, TextFormatting.GREEN, "Took all " + all.size() + " stacks!"
                        + (dropped > 0 ? " \u00a7c(" + dropped + " dropped \u2014 inv full!)" : ""));
                openMyOrders(p);
            } else {

                ItemStack taken = od2.collectOneFromOrder(uid2, orderId, realIdx);
                if (!taken.isEmpty()) {
                    if (!p.inventory.addItemStackToInventory(taken)) p.dropItem(taken, false);
                }
                openOrderCollection(p, orderId, pg);
            }
        }, st);
    }


    private static void handleOrdersCollect(EntityPlayerMP player) {
        openMyOrders(player);
    }

    // =========================================================================
    // /sell Confirmation GUI
    // =========================================================================

    public static void openSellGui(EntityPlayerMP player) {
        long[] preview = CommandSell.scanSellableItems(player);
        long previewItems = preview[0];
        long previewCoins = preview[1];

        ItemStack held = player.getHeldItemMainhand();
        SellBlacklistData bl = SellBlacklistData.get(player.getServer().getWorld(0));
        boolean heldBlacklisted = !held.isEmpty() && bl.isBlacklisted(player.getUniqueID(), held);

        InventoryBasic inv = new InventoryBasic("\u00a7a\u00a7lQuick Sell", true, 27);

        // Fill background with gray panes
        ItemStack gray = new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 7);
        gray.setStackDisplayName("\u00a7r");
        for (int i = 0; i < 27; i++) inv.setInventorySlotContents(i, gray.copy());

        // Slot 4 \u2014 Info/preview
        inv.setInventorySlotContents(4, createButton(new ItemStack(Items.PAPER),
                "\u00a7e\u00a7lQuick Sell Preview",
                previewItems > 0
                        ? "\u00a77Items to sell: \u00a7f" + String.format("%,d", previewItems)
                        : "\u00a7cNo matching buy orders found!",
                previewItems > 0
                        ? "\u00a77Estimated: \u00a76" + formatShortNumber(previewCoins) + " coins"
                        : "",
                "\u00a77Blacklisted items are skipped."));

        // Slot 11 \u2014 Sell All (green when sellable, red when nothing)
        if (previewItems > 0) {
            inv.setInventorySlotContents(11, createButton(
                    new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 5),
                    "\u00a7a\u00a7lSELL ALL",
                    "\u00a77Sell \u00a7f" + String.format("%,d", previewItems) + " \u00a77item(s)",
                    "\u00a77Est. \u00a76" + formatShortNumber(previewCoins) + " coins"));
        } else {
            inv.setInventorySlotContents(11, createButton(
                    new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14),
                    "\u00a7c\u00a7lNOTHING TO SELL",
                    "\u00a77No items match active buy orders"));
        }

        // Slot 13 \u2014 Blacklist toggle for held item
        if (!held.isEmpty()) {
            if (heldBlacklisted) {
                inv.setInventorySlotContents(13, createButton(
                        new ItemStack(net.minecraft.init.Items.DYE, 1, 10),
                        "\u00a7a\u00a7lUNBLACKLIST HELD ITEM",
                        "\u00a77Item: \u00a7f" + held.getDisplayName(),
                        "\u00a77Click to allow /sell to use this item"));
            } else {
                inv.setInventorySlotContents(13, createButton(
                        new ItemStack(Blocks.BARRIER),
                        "\u00a7c\u00a7lBLACKLIST HELD ITEM",
                        "\u00a77Item: \u00a7f" + held.getDisplayName(),
                        "\u00a77This item will be skipped by /sell"));
            }
        } else {
            inv.setInventorySlotContents(13, createButton(
                    new ItemStack(Items.PAPER),
                    "\u00a77No Item Held",
                    "\u00a77Hold an item to blacklist/unblacklist it"));
        }

        // Slot 15 \u2014 Cancel
        inv.setInventorySlotContents(15, createButton(
                new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 14),
                "\u00a7c\u00a7lCANCEL", ""));

        GuiState st = new GuiState(ViewType.AUCTION_SELL);
        openGui(player, inv, (p, si, c) -> {
            if (si == 11 && previewItems > 0) {
                GuiManager.closeGui(p);
                p.closeScreen();
                CommandSell.doSell(p);
            } else if (si == 13 && !held.isEmpty()) {
                SellBlacklistData bl2 = SellBlacklistData.get(p.getServer().getWorld(0));
                if (heldBlacklisted) {
                    bl2.removeFromBlacklist(p.getUniqueID(), held);
                    msg(p, TextFormatting.GREEN, "Removed " + held.getDisplayName() + " \u00a7afrom the sell blacklist.");
                } else {
                    bl2.addToBlacklist(p.getUniqueID(), held);
                    msg(p, TextFormatting.YELLOW, "Added " + held.getDisplayName() + " \u00a7eto the sell blacklist.");
                }
                openSellGui(p);
            } else if (si == 15) {
                GuiManager.closeGui(p);
                p.closeScreen();
            }
        }, st);
    }

    // =========================================================================
    // /collections Leaderboard GUI
    // =========================================================================

    public static void openCollectionsGui(EntityPlayerMP player, int page, String searchQuery) {
        CollectionsData cd = CollectionsData.get(player.getServer().getWorld(0));
        List<String> topItems = cd.getTopItems(ITEMS_PER_PAGE * 10, searchQuery); // fetch enough for paging
        boolean hasSearch = searchQuery != null && !searchQuery.isEmpty();

        int totalPages = Math.max(1, (int) Math.ceil((double) topItems.size() / ITEMS_PER_PAGE));
        int start = (page - 1) * ITEMS_PER_PAGE;
        List<String> pageItems = topItems.subList(Math.min(start, topItems.size()),
                Math.min(start + ITEMS_PER_PAGE, topItems.size()));

        InventoryBasic inv = new InventoryBasic("\u00a7d\u00a7lCollections", true, 54);
        fillBorder(inv);

        for (int i = 0; i < pageItems.size(); i++) {
            String itemKey = pageItems.get(i);
            ItemStack sample = cd.getSampleItem(itemKey);
            long total = cd.getTotalVolume(itemKey);
            int playerRank = cd.getPlayerRank(itemKey, player.getUniqueID());

            if (sample.isEmpty()) {
                sample = new ItemStack(Items.PAPER);
                sample.setStackDisplayName("\u00a77" + itemKey);
            }

            String rankStr = playerRank > 0 ? "\u00a7eYour rank: \u00a7f#" + playerRank : "\u00a77You have no sales yet";
            inv.setInventorySlotContents(ITEM_SLOTS[i], addLore(sample,
                    "",
                    "\u00a78--------------------",
                    "\u00a77Total sold: \u00a7f" + String.format("%,d", total),
                    rankStr,
                    "\u00a7e> Click for leaderboard"));
        }

        if (topItems.isEmpty()) {
            ItemStack info = createButton(new ItemStack(Items.PAPER),
                    "\u00a7cNo sales recorded yet",
                    "\u00a77Sales are tracked when items are sold",
                    "\u00a77via /sell or by filling buy orders.");
            inv.setInventorySlotContents(SLOT_PAGE_INFO, info);
        }

        if (page > 1) inv.setInventorySlotContents(SLOT_PREV, createButton(
                new ItemStack(Items.ARROW), "\u00a7ePrev Page", "\u00a77Page " + (page - 1)));
        if (page < totalPages) inv.setInventorySlotContents(SLOT_NEXT, createButton(
                new ItemStack(Items.ARROW), "\u00a7eNext Page", "\u00a77Page " + (page + 1)));
        inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(
                new ItemStack(Items.PAPER), "\u00a7fCollections",
                "\u00a77Page " + page + "/" + totalPages,
                "\u00a77Top items by total volume sold"));

        if (hasSearch) {
            inv.setInventorySlotContents(SLOT_ACTION_3, createButton(new ItemStack(Blocks.BARRIER),
                    "\u00a7c\u00a7lClear Search", "\u00a77Searching: \u00a7e" + searchQuery));
        } else {
            inv.setInventorySlotContents(SLOT_ACTION_3, createButton(new ItemStack(Items.COMPASS),
                    "\u00a7b\u00a7lSearch", "\u00a77Click to search collections"));
        }

        final int pg = page;
        final int tp = totalPages;
        GuiState st = new GuiState(ViewType.ORDERS_COLLECTION); // reuse existing view type
        st.currentPage = page;
        st.searchQuery = searchQuery;

        openGui(player, inv, (p, si, c) -> {
            if (si == SLOT_PREV && pg > 1) { openCollectionsGui(p, pg - 1, searchQuery); return; }
            if (si == SLOT_NEXT && pg < tp) { openCollectionsGui(p, pg + 1, searchQuery); return; }
            if (si == SLOT_ACTION_3) {
                if (hasSearch) openCollectionsGui(p, 1, null);
                else {
                    msg(p, TextFormatting.YELLOW, "Type your search on the sign and click Done!");
                    SignInputHandler.openSignInput(p, (p2, text) -> {
                        openCollectionsGui(p2, 1, text.isEmpty() ? null : text);
                    }, "", "", "", "");
                }
                return;
            }

            int idx = itemIndex(si);
            if (idx < 0 || idx >= pageItems.size()) return;
            openCollectionsLeaderboard(p, pageItems.get(idx));
        }, st);
    }

    private static void openCollectionsLeaderboard(EntityPlayerMP player, String itemKey) {
        CollectionsData cd = CollectionsData.get(player.getServer().getWorld(0));
        List<java.util.Map.Entry<java.util.UUID, Long>> board = cd.getLeaderboard(itemKey);

        ItemStack sample = cd.getSampleItem(itemKey);
        String itemName = sample.isEmpty() ? itemKey : sample.getDisplayName();

        InventoryBasic inv = new InventoryBasic("\u00a7d\u00a7l" + itemName + " Leaderboard", true, 54);
        fillBorder(inv);

        // Show top 10 entries
        String[] medals = {"\u00a76\u272a", "\u00a77\u272a", "\u00a7c\u272a", "\u00a7f#4", "\u00a7f#5",
                "\u00a7f#6", "\u00a7f#7", "\u00a7f#8", "\u00a7f#9", "\u00a7f#10"};

        for (int i = 0; i < Math.min(board.size(), 10); i++) {
            java.util.Map.Entry<java.util.UUID, Long> entry = board.get(i);
            String name = cd.getPlayerName(entry.getKey());
            String medal = i < medals.length ? medals[i] : "\u00a7f#" + (i + 1);
            boolean isMe = entry.getKey().equals(player.getUniqueID());

            ItemStack slot = createButton(new ItemStack(Items.PAPER),
                    medal + " \u00a7f" + name + (isMe ? " \u00a7a(You)" : ""),
                    "\u00a77Sold: \u00a7f" + String.format("%,d", entry.getValue()) + " items");
            inv.setInventorySlotContents(ITEM_SLOTS[i], slot);
        }

        if (board.isEmpty()) {
            inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                    "\u00a7cNo sales recorded for this item yet", ""));
        }

        // Show player's own rank if not in top 10
        int rank = cd.getPlayerRank(itemKey, player.getUniqueID());
        if (rank > 10) {
            long myTotal = cd.getLeaderboard(itemKey).stream()
                    .filter(e -> e.getKey().equals(player.getUniqueID()))
                    .mapToLong(java.util.Map.Entry::getValue).sum();
            inv.setInventorySlotContents(SLOT_PAGE_INFO, createButton(new ItemStack(Items.PAPER),
                    "\u00a7eYour rank: \u00a7f#" + rank,
                    "\u00a77Total sold: \u00a7f" + String.format("%,d", myTotal)));
        }

        // Back button
        inv.setInventorySlotContents(SLOT_PREV, createButton(new ItemStack(Items.ARROW),
                "\u00a7eBack to Collections", ""));

        GuiState st = new GuiState(ViewType.ORDERS_COLLECTION_ITEMS);
        openGui(player, inv, (p, si, c) -> {
            if (si == SLOT_PREV) { openCollectionsGui(p, 1, null); }
        }, st);
    }
}




