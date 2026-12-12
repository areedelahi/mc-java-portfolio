package com.dregoraauctions.gui;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.server.SPacketOpenWindow;
import net.minecraft.util.text.TextComponentString;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GuiManager {

    private static final Map<UUID, GuiState> openGuis = new HashMap<>();

    public enum ViewType {
        AUCTION_MAIN,
        AUCTION_MY_LISTINGS,
        AUCTION_CONFIRM_BUY,
        AUCTION_SELL,
        SHOP_MAIN,
        SHOP_CONFIRM_BUY,
        ORDERS_MAIN,
        ORDERS_CREATE,
        ORDERS_MY_ORDERS,
        ORDERS_FILL,
        ORDERS_CONFIRM_FILL,
        ORDERS_COLLECTION,
        ORDERS_COLLECTION_ITEMS,
        DUEL_KIT_SELECT
    }

    public enum SortMode {
        NEWEST("Newest First"),
        PRICE_LOW("Price: Low \u2192 High"),
        PRICE_HIGH("Price: High \u2192 Low"),
        ENDING_SOON("Ending Soon");

        private final String displayName;
        SortMode(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }

        public SortMode next() {
            SortMode[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }

    public static class GuiState {
        public ViewType viewType;
        public int currentPage;
        public UUID selectedListingId;
        public int selectedShopIndex;
        public String searchQuery;
        public SortMode sortMode = SortMode.NEWEST;
        public UUID selectedOrderId;
        public long wager;

        public GuiState(ViewType viewType) {
            this.viewType = viewType;
            this.currentPage = 1;
        }
    }

    public static void openGui(EntityPlayerMP player, InventoryBasic inventory, FakeContainer.ClickHandler clickHandler, GuiState state) {

        System.out.println("[DEBUG-DREGORA] [GuiManager] openGui called for " + player.getName()
                + ". currentOpenContainer=" + player.openContainer.getClass().getSimpleName()
                + ", currentWindowId=" + player.currentWindowId);

        if (player.openContainer instanceof FakeContainer) {
            FakeContainer active = (FakeContainer) player.openContainer;
            if (active.getChestSlotCount() == inventory.getSizeInventory()) {
                System.out.println("[DEBUG-DREGORA] [GuiManager] Reusing existing FakeContainer. windowId=" + active.windowId);
                active.setClickHandler(clickHandler);
                InventoryBasic activeInv = active.getChestInventory();
                for (int i = 0; i < inventory.getSizeInventory(); i++) {
                    activeInv.setInventorySlotContents(i, inventory.getStackInSlot(i));
                }
                // Send only the chest portion of the container, not the player inventory slots.
                // sendContainerToPlayer sends ALL slots including the player's real inventory
                // mapped as StaticSlots, creating a stale snapshot that causes desync after close.
                for (int i = 0; i < inventory.getSizeInventory(); i++) {
                    player.connection.sendPacket(new net.minecraft.network.play.server.SPacketSetSlot(
                            active.windowId, i, activeInv.getStackInSlot(i)));
                }
                openGuis.put(player.getUniqueID(), state);
                return;
            }
        }

        player.getNextWindowId();

        FakeContainer container = new FakeContainer(player.inventory, inventory);
        container.setClickHandler(clickHandler);
        container.windowId = player.currentWindowId;

        System.out.println("[DEBUG-DREGORA] [GuiManager] Opening NEW FakeContainer. windowId=" + player.currentWindowId);

        player.connection.sendPacket(new SPacketOpenWindow(
                player.currentWindowId, "minecraft:container",
                inventory.getDisplayName(), inventory.getSizeInventory()));

        player.openContainer = container;
        player.openContainer.addListener(player);

        // CRITICAL: Do NOT call sendContainerToPlayer(container) here.
        // That method sends SPacketWindowItems with ALL 90 slots — including the
        // player's real inventory mapped as StaticSlots — which poisons the
        // inventoryContainer.inventoryItemStacks cache with a snapshot of the
        // player's inventory at GUI-open time. Minecraft's detectAndSendChanges()
        // then rubber-bands any inventory movement back to that snapshot every tick.
        // Instead, send only the chest slots so the player inventory cache is never touched.
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            player.connection.sendPacket(new net.minecraft.network.play.server.SPacketSetSlot(
                    player.currentWindowId, i, inventory.getStackInSlot(i)));
        }
        // Clear cursor
        player.connection.sendPacket(new net.minecraft.network.play.server.SPacketSetSlot(-1, -1, net.minecraft.item.ItemStack.EMPTY));

        openGuis.put(player.getUniqueID(), state);
    }

    public static void closeGui(EntityPlayerMP player) {
        System.out.println("[DEBUG-DREGORA] [GuiManager] closeGui called for " + player.getName()
                + ". openContainer=" + player.openContainer.getClass().getSimpleName()
                + ", windowId=" + player.currentWindowId);
        openGuis.remove(player.getUniqueID());
        // Reset server-side openContainer so server agrees with the client about
        // which window is active. Without this, openContainer stays as FakeContainer
        // and vanilla's detectAndSendChanges() loop keeps comparing against the
        // stale FakeContainer slot data.
        // NOTE: Do NOT call removeListener() here — it uses an obfuscated name
        // (func_82847_b) that differs between compile-time and runtime mappings,
        // causing NoSuchMethodError. Minecraft's closeContainer() already removes
        // listeners before PlayerContainerEvent.Close fires, so this is safe.
        if (player.openContainer instanceof FakeContainer) {
            player.openContainer = player.inventoryContainer;
            System.out.println("[DEBUG-DREGORA] [GuiManager] Reset openContainer to inventoryContainer.");
        }
    }

    public static GuiState getState(UUID player) {
        return openGuis.get(player);
    }

    public static boolean hasOpenGui(UUID player) {
        return openGuis.containsKey(player);
    }

    public static ItemStack createBorderPane() {
        ItemStack pane = new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 15); 
        pane.setStackDisplayName("\u00a7r"); 
        return pane;
    }

    public static ItemStack createFillerPane() {
        ItemStack pane = new ItemStack(Blocks.STAINED_GLASS_PANE, 1, 7); 
        pane.setStackDisplayName("\u00a7r");
        return pane;
    }

    public static ItemStack createButton(ItemStack base, String name, String... lore) {
        base.setStackDisplayName(name);
        if (lore.length > 0) {
            NBTTagCompound display = base.getOrCreateSubCompound("display");
            NBTTagList loreList = new NBTTagList();
            for (String line : lore) {
                loreList.appendTag(new NBTTagString(line));
            }
            display.setTag("Lore", loreList);
        }
        return base;
    }

    public static ItemStack addLore(ItemStack original, String... lore) {
        ItemStack copy = original.copy();
        NBTTagCompound display = copy.getOrCreateSubCompound("display");

        // Grab any existing lore the item already has (enchant descriptions, custom text, etc.)
        NBTTagList existingLore;
        if (display.hasKey("Lore")) {
            existingLore = display.getTagList("Lore", 8);
        } else {
            existingLore = new NBTTagList();
        }

        // Build a new list: our injected lines FIRST, then the item's own lore below.
        // This ensures Price and "Click to buy" are always visible at the top of the
        // tooltip regardless of how many enchants or custom lore lines the item has.
        NBTTagList newLore = new NBTTagList();
        for (String line : lore) {
            newLore.appendTag(new NBTTagString(line));
        }
        for (int i = 0; i < existingLore.tagCount(); i++) {
            newLore.appendTag(existingLore.get(i));
        }
        display.setTag("Lore", newLore);
        return copy;
    }

    public static final int[] ITEM_SLOTS = {
        10, 11, 12, 13, 14, 15, 16,
        19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 31, 32, 33, 34,
        37, 38, 39, 40, 41, 42, 43
    };

    public static final int ITEMS_PER_PAGE = ITEM_SLOTS.length; 

    public static final int SLOT_PREV = 45;
    public static final int SLOT_NEXT = 53;
    public static final int SLOT_PAGE_INFO = 49;
    public static final int SLOT_ACTION_1 = 46; 
    public static final int SLOT_ACTION_2 = 47;
    public static final int SLOT_ACTION_3 = 50;
    public static final int SLOT_ACTION_4 = 51; 
    public static final int SLOT_ACTION_5 = 52; 

    public static void fillBorder(InventoryBasic inv) {

        for (int i = 0; i < 9; i++) {
            inv.setInventorySlotContents(i, createBorderPane());
        }

        for (int row = 1; row <= 4; row++) {
            inv.setInventorySlotContents(row * 9, createBorderPane());
            inv.setInventorySlotContents(row * 9 + 8, createBorderPane());
        }

        for (int i = 45; i < 54; i++) {
            inv.setInventorySlotContents(i, createBorderPane());
        }

        for (int slot : ITEM_SLOTS) {
            inv.setInventorySlotContents(slot, createFillerPane());
        }
    }
}
