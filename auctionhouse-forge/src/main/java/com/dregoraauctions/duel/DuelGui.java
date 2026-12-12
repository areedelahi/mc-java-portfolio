package com.dregoraauctions.duel;

import com.dregoraauctions.gui.GuiManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextFormatting;

import java.util.List;

import static com.dregoraauctions.gui.GuiManager.*;
import static com.dregoraauctions.duel.DuelInventoryHelper.msg;

/**
 * Kit selection GUI for /duel.
 *
 * Opens a 54-slot chest GUI to the challenger. Each configured kit gets a button
 * showing its name and first non-empty item as the icon. A "No Kit" button is
 * always present at the end. Clicking a kit button calls DuelManager.sendChallenge().
 *
 * Follows the exact same pattern as AuctionGui: build InventoryBasic, call openGui().
 */
public class DuelGui {

    private static final int CANCEL_SLOT = 49;

    public static void openKitSelect(EntityPlayerMP challenger, EntityPlayerMP target,
                                      MinecraftServer server, long wager) {
        DuelData data = DuelData.get(server.getWorld(0));
        List<String> kitNames = data.getKitNames();

        InventoryBasic inv = new InventoryBasic(
                "\u00a7b\u00a7lSelect a Kit", true, 54);

        // Border
        fillBorder(inv);

        // Kit buttons — fill grid slots (same ITEM_SLOTS from GuiManager)
        // We just place them left-to-right in the inner grid, up to 28 kits
        int[] gridSlots = ITEM_SLOTS; // 28 slots available in a 54-slot GUI

        int i = 0;
        for (; i < kitNames.size() && i < gridSlots.length - 1; i++) {
            String kitName = kitNames.get(i);
            DuelData.SavedKit kit = data.getKit(kitName);
            if (kit == null) continue;

            // Icon: first non-empty item in the kit inventory, fallback to a sword
            ItemStack icon = findFirstItem(kit);
            if (icon == null || icon.isEmpty()) icon = new ItemStack(Items.IRON_SWORD);
            else icon = icon.copy();

            String displayName = kit.displayName != null && !kit.displayName.isEmpty()
                    ? kit.displayName : kitName;

            ItemStack button = createButton(icon,
                    TextFormatting.YELLOW + "" + TextFormatting.BOLD + displayName,
                    TextFormatting.GRAY + "Click to duel with this kit");

            // Strip any CanPlaceOn / CanDestroy NBT that could cause display issues
            if (button.hasTagCompound()) {
                button.getTagCompound().removeTag("CanPlaceOn");
                button.getTagCompound().removeTag("CanDestroy");
            }

            inv.setInventorySlotContents(gridSlots[i], button);
        }

        // "No Kit" button — always present
        if (i < gridSlots.length) {
            inv.setInventorySlotContents(gridSlots[i],
                    createButton(new ItemStack(Items.LEATHER_CHESTPLATE),
                            TextFormatting.GOLD + "" + TextFormatting.BOLD + "No Kit",
                            TextFormatting.GRAY + "Fight with your own gear",
                            TextFormatting.GRAY + "Your items are saved and returned"));
        }

        // Cancel button
        inv.setInventorySlotContents(CANCEL_SLOT,
                createButton(new ItemStack(Blocks.BARRIER),
                        TextFormatting.RED + "" + TextFormatting.BOLD + "Cancel", ""));

        // Click handler
        GuiState state = new GuiState(ViewType.DUEL_KIT_SELECT);
        state.wager = wager;
        final List<String> finalKitNames = kitNames;
        openGui(challenger, inv, (player, slotId, clickType) -> {
            if (slotId == CANCEL_SLOT) {
                GuiManager.closeGui(player);
                player.closeScreen();
                msg(player, TextFormatting.GRAY, "Duel request cancelled.");
                return;
            }

            // Find which kit was clicked
            int idx = slotIndex(slotId, gridSlots);
            if (idx < 0) return;

            String kitName;
            if (idx < finalKitNames.size()) {
                kitName = finalKitNames.get(idx);
            } else if (idx == finalKitNames.size()) {
                kitName = "NO_KIT";
            } else {
                return; // empty slot
            }

            if (kitName != null && !kitName.equals("NO_KIT")) {
                if (DuelData.get(server.getWorld(0)).getKit(kitName) == null) return;
            }

            GuiManager.closeGui(player);
            player.closeScreen();

            // Re-fetch target to make sure still online
            EntityPlayerMP currentTarget = player.getServer().getPlayerList()
                    .getPlayerByUsername(target.getName());
            if (currentTarget == null) {
                msg(player, TextFormatting.RED,
                        target.getName() + " is no longer online.");
                return;
            }

            DuelManager.sendChallenge(player, currentTarget,
                    kitName.equals("NO_KIT") ? null : kitName,
                    server, state.wager);
        }, state);
    }

    // ────────────────────────────────────────────────────────────────────────
    // Helpers
    // ────────────────────────────────────────────────────────────────────────

    private static ItemStack findFirstItem(DuelData.SavedKit kit) {
        // Check hotbar first (slots 0-8), then rest of inventory
        if (kit.inventory != null) {
            for (int i = 0; i < 9 && i < kit.inventory.length; i++) {
                if (kit.inventory[i] != null && !kit.inventory[i].isEmpty())
                    return kit.inventory[i];
            }
            for (int i = 9; i < kit.inventory.length; i++) {
                if (kit.inventory[i] != null && !kit.inventory[i].isEmpty())
                    return kit.inventory[i];
            }
        }
        // Armour slots
        if (kit.armor != null) {
            for (int i = kit.armor.length - 1; i >= 0; i--) {
                if (kit.armor[i] != null && !kit.armor[i].isEmpty())
                    return kit.armor[i];
            }
        }
        return null;
    }

    /** Returns the index (0-based) of slotId within the gridSlots array, or -1. */
    private static int slotIndex(int slotId, int[] gridSlots) {
        for (int i = 0; i < gridSlots.length; i++) {
            if (gridSlots[i] == slotId) return i;
        }
        return -1;
    }
}
