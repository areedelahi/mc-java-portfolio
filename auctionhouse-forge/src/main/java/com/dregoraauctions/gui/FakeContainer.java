package com.dregoraauctions.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class FakeContainer extends Container {

    private final InventoryBasic chestInventory;
    private final int chestSlotCount;
    private ClickHandler clickHandler;

    private static final Map<UUID, Long> lastClickTime = new ConcurrentHashMap<>();
    private static final long DEBOUNCE_MS = 80L;

    public interface ClickHandler {
        void onClick(EntityPlayerMP player, int slotId, ClickType clickType);
    }

    public static class StaticSlot extends Slot {
        public StaticSlot(net.minecraft.inventory.IInventory inventoryIn, int index, int xPosition, int yPosition) {
            super(inventoryIn, index, xPosition, yPosition);
        }

        @Override
        public boolean canTakeStack(EntityPlayer playerIn) {
            return false;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return false;
        }
    }

    public FakeContainer(InventoryPlayer playerInv, InventoryBasic chestInventory) {
        this.chestInventory = chestInventory;
        this.chestSlotCount = chestInventory.getSizeInventory();
        int numRows = chestSlotCount / 9;

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new StaticSlot(chestInventory, col + row * 9, 8 + col * 18, 18 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new StaticSlot(playerInv, col + row * 9 + 9,
                        8 + col * 18, 103 + row * 18 + (numRows - 4) * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new StaticSlot(playerInv, col, 8 + col * 18, 161 + (numRows - 4) * 18));
        }
    }

    public void setClickHandler(ClickHandler handler) {
        this.clickHandler = handler;
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            EntityPlayerMP playerMP = (EntityPlayerMP) player;

            System.out.println("[DEBUG-DREGORA] FakeContainer.slotClick called. slotId: " + slotId + ", dragType: " + dragType + ", clickType: " + clickTypeIn);
            System.out.println("[DEBUG-DREGORA] Player openContainer is: " + playerMP.openContainer.getClass().getName() + " (this=" + this.getClass().getName() + ")");

            if (playerMP.openContainer != this) {
                System.out.println("[DEBUG-DREGORA] Mismatched container! Returning EMPTY.");
                return ItemStack.EMPTY;
            }

            boolean isRealClick = clickTypeIn == ClickType.PICKUP
                    && slotId >= 0 && slotId < chestSlotCount;

            if (isRealClick && clickHandler != null) {
                UUID uid = playerMP.getUniqueID();
                long now = System.currentTimeMillis();
                Long last = lastClickTime.get(uid);
                if (last == null || (now - last) >= DEBOUNCE_MS) {
                    System.out.println("[DEBUG-DREGORA] Valid click. Executing clickHandler.onClick.");
                    lastClickTime.put(uid, now);
                    clickHandler.onClick(playerMP, slotId, clickTypeIn);
                } else {
                    System.out.println("[DEBUG-DREGORA] Click debounced.");
                }
            }

            // If the clickHandler opened a new container or changed state, do not send stale updates!
            if (playerMP.openContainer != this || SignInputHandler.hasActiveSession(playerMP.getUniqueID())) {
                System.out.println("[DEBUG-DREGORA] Container changed or Sign Session active. Aborting stale sync.");
                return ItemStack.EMPTY;
            }

            System.out.println("[DEBUG-DREGORA] Clearing cursor for player.");
            // Only clear the cursor (ghost item) — do NOT resend the entire container.
            // sendContainerToPlayer(this) sends SPacketWindowItems with ALL slots including
            // the player's real inventory mapped as StaticSlots, which causes the client to
            // cache a stale inventory snapshot that persists after the GUI closes.
            playerMP.connection.sendPacket(new net.minecraft.network.play.server.SPacketSetSlot(-1, -1, ItemStack.EMPTY));

            if (slotId >= 0 && slotId < inventorySlots.size()) {
                playerMP.connection.sendPacket(new net.minecraft.network.play.server.SPacketSetSlot(this.windowId, slotId, getSlot(slotId).getStack()));
            }
            System.out.println("[DEBUG-DREGORA] FakeContainer.slotClick finished.");
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }

    @Override
    public boolean canDragIntoSlot(Slot slot) {
        return false;
    }

    public int getChestSlotCount() {
        return chestSlotCount;
    }

    public InventoryBasic getChestInventory() {
        return chestInventory;
    }
}
