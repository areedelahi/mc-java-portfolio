package com.dregoraauctions.gui;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.NonNullList;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class InventorySyncFix {

    private final Set<UUID> signSessionsSeen = new HashSet<>();

    // Players whose FakeContainer just closed — pending a 1-tick-delayed resync.
    // Value = tick counter at which the close was detected.
    private final Map<UUID, Long> pendingResync = new HashMap<>();
    private long tickCount = 0;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        tickCount++;

        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return;
        }

        // --- Force unlock inventoryContainer for all players ---
        // Vanilla processClickWindow can incorrectly lock inventoryContainer if closeScreen()
        // is called mid-packet processing. This guarantees they never get permanently locked out.
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            if (player.openContainer == player.inventoryContainer) {
                player.inventoryContainer.setCanCraft(player, true);
            }
        }

        // --- Process delayed resyncs (1 tick after FakeContainer close) ---
        if (!pendingResync.isEmpty()) {
            pendingResync.entrySet().removeIf(entry -> {
                if (tickCount - entry.getValue() >= 2) {
                    // At least 2 ticks have passed — safe to resync now.
                    EntityPlayerMP player = server.getPlayerList().getPlayerByUUID(entry.getKey());
                    if (player != null) {
                        System.out.println("[DEBUG-DREGORA] [InventorySyncFix] Delayed resync firing for "
                                + player.getName()
                                + ". openContainer=" + player.openContainer.getClass().getSimpleName()
                                + ", windowId=" + player.currentWindowId);
                        // Only resync if the player has no GUI open.
                        // If they opened another GUI, that GUI's sendContainerToPlayer already updated them.
                        if (player.openContainer == player.inventoryContainer) {
                            System.out.println("[DEBUG-DREGORA] [InventorySyncFix] Player has no GUI. Sending inventory resync.");
                            // CRITICAL: do NOT use inventoryContainer.getInventory() — it returns
                            // inventoryItemStacks which is a STALE CACHED SNAPSHOT of what was last
                            // sent to the client, not the actual current server inventory.
                            // Instead, read directly from each slot's actual stack.
                            NonNullList<ItemStack> actualInv = NonNullList.create();
                            for (Slot slot : player.inventoryContainer.inventorySlots) {
                                actualInv.add(slot.getStack());
                            }
                            System.out.println("[DEBUG-DREGORA] [InventorySyncFix] Sending " + actualInv.size() + " slots from actual slot data.");
                            net.minecraft.network.play.server.SPacketWindowItems packet =
                                    new net.minecraft.network.play.server.SPacketWindowItems(0, actualInv);
                            player.connection.sendPacket(packet);
                            player.connection.sendPacket(
                                    new net.minecraft.network.play.server.SPacketSetSlot(-1, -1, ItemStack.EMPTY));
                            // Also update the container's own cache so detectAndSendChanges
                            // doesn't immediately overwrite us with the old snapshot.
                            player.inventoryContainer.detectAndSendChanges();
                        } else {
                            System.out.println("[DEBUG-DREGORA] [InventorySyncFix] Player has GUI open ("
                                    + player.openContainer.getClass().getSimpleName()
                                    + "). Skipping resync.");
                        }
                    }
                    return true; // remove from map
                }
                return false;
            });
        }

        // --- Track sign sessions ---
        HashSet<UUID> activeSessions = new HashSet<>();
        for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUniqueID();
            if (SignInputHandler.hasActiveSession(uuid)) {
                activeSessions.add(uuid);
            }
        }
        this.signSessionsSeen.retainAll(activeSessions);
        this.signSessionsSeen.addAll(activeSessions);
    }

    @SubscribeEvent
    public void onContainerClose(PlayerContainerEvent.Close event) {
        if (!(event.getEntityPlayer() instanceof EntityPlayerMP)) {
            return;
        }

        EntityPlayerMP player = (EntityPlayerMP) event.getEntityPlayer();
        String containerName = event.getContainer().getClass().getSimpleName();

        System.out.println("[DEBUG-DREGORA] [InventorySyncFix] onContainerClose fired. container=" + containerName
                + ", player=" + player.getName()
                + ", currentOpenContainer=" + player.openContainer.getClass().getSimpleName()
                + ", tick=" + tickCount);

        if (containerName.contains("FakeContainer")) {
            // Save the FakeContainer's actual windowId BEFORE closeGui resets openContainer.
            // closeScreen() (called by SignInputHandler) sends SPacketCloseWindow(openContainer.windowId)
            // AFTER resetting openContainer to inventoryContainer — so it sends windowId=0 instead
            // of the FakeContainer's windowId (e.g. 1). The client ignores SPacketCloseWindow(0)
            // because its current open window is 1, so the FakeContainer stays visually open on the
            // client. The player then sends inventory clicks with windowId=1 but the server has
            // openContainer.windowId=0 → mismatch → rubber band. Fix: send the correct windowId.
            int fakeContainerWindowId = event.getContainer().windowId;
            System.out.println("[DEBUG-DREGORA] [InventorySyncFix] FakeContainer closed (windowId=" + fakeContainerWindowId + "). Sending correct SPacketCloseWindow and scheduling resync.");
            GuiManager.closeGui(player);
            // Force-close the correct window on the client so it stops sending clicks with old windowId.
            player.connection.sendPacket(new net.minecraft.network.play.server.SPacketCloseWindow(fakeContainerWindowId));
            // Schedule resync for 2 ticks later so client has processed the close packet first.
            pendingResync.put(player.getUniqueID(), tickCount);
        }
    }
}
