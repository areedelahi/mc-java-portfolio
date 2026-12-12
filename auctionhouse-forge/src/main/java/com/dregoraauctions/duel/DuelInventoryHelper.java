package com.dregoraauctions.duel;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.Loader;

import java.util.ArrayList;

/**
 * Shared inventory helpers used by DuelManager and CommandArena.
 * Centralises the snapshot/restore/apply logic so neither class duplicates it.
 */
public class DuelInventoryHelper {

    /** Snapshot a player's full inventory + armor + offhand into a PlayerSaveState. */
    public static DuelData.PlayerSaveState snapshotPlayer(EntityPlayerMP player) {
        DuelData.PlayerSaveState state = new DuelData.PlayerSaveState();

        state.inventory = new ItemStack[36];
        for (int i = 0; i < 36; i++) {
            ItemStack s = player.inventory.getStackInSlot(i);
            state.inventory[i] = s.isEmpty() ? ItemStack.EMPTY : s.copy();
        }

        state.armor = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            ItemStack s = player.inventory.armorInventory.get(i);
            state.armor[i] = s.isEmpty() ? ItemStack.EMPTY : s.copy();
        }

        ItemStack oh = player.inventory.offHandInventory.get(0);
        state.offhand = oh.isEmpty() ? ItemStack.EMPTY : oh.copy();

        state.x     = player.posX;
        state.y     = player.posY;
        state.z     = player.posZ;
        state.yaw   = player.rotationYaw;
        state.pitch = player.rotationPitch;
        state.dimension = player.dimension;
        
        state.potions = new ArrayList<>(player.getActivePotionEffects());
        
        if (Loader.isModLoaded("baubles")) {
            baubles.api.cap.IBaublesItemHandler baublesHandler = baubles.api.BaublesApi.getBaublesHandler(player);
            if (baublesHandler != null) {
                int slots = baublesHandler.getSlots();
                state.baubles = new ItemStack[slots];
                for (int i = 0; i < slots; i++) {
                    ItemStack b = baublesHandler.getStackInSlot(i);
                    state.baubles[i] = b.isEmpty() ? ItemStack.EMPTY : b.copy();
                }
            }
        }

        return state;
    }

    /**
     * Snapshot a player's full inventory + armor + offhand into a SavedKit.
     * Used by /arena kit save — same loop as snapshotPlayer but into a different data class.
     */
    public static DuelData.SavedKit snapshotKit(EntityPlayerMP player, String displayName) {
        DuelData.SavedKit kit = new DuelData.SavedKit();
        kit.displayName = displayName;

        kit.inventory = new ItemStack[36];
        for (int i = 0; i < 36; i++) {
            ItemStack s = player.inventory.getStackInSlot(i);
            kit.inventory[i] = s.isEmpty() ? ItemStack.EMPTY : s.copy();
        }

        kit.armor = new ItemStack[4];
        for (int i = 0; i < 4; i++) {
            ItemStack s = player.inventory.armorInventory.get(i);
            kit.armor[i] = s.isEmpty() ? ItemStack.EMPTY : s.copy();
        }

        ItemStack oh = player.inventory.offHandInventory.get(0);
        kit.offhand = oh.isEmpty() ? ItemStack.EMPTY : oh.copy();

        return kit;
    }

    /** Clear only baubles and strip race transformations / potion effects / flight. */
    public static void clearBaubles(EntityPlayerMP player) {
        if (Loader.isModLoaded("baubles")) {
            baubles.api.cap.IBaublesItemHandler baublesHandler = baubles.api.BaublesApi.getBaublesHandler(player);
            if (baublesHandler != null) {
                for (int i = 0; i < baublesHandler.getSlots(); i++) {
                    ItemStack stack = baublesHandler.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        safeOnUnequip(stack, player);
                        baublesHandler.setStackInSlot(i, ItemStack.EMPTY);
                    }
                }

                // If xat (Trinkets and Baubles) is loaded, equip a race override ring (e.g. goblin_ring, elf_ring)
                // into slot 0 to temporarily override permanent Dragon Gem race capabilities during the duel
                if (Loader.isModLoaded("xat")) {
                    net.minecraft.item.Item overrideRing = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("xat", "goblin_ring"));
                    if (overrideRing == null) {
                        overrideRing = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("xat", "elf_ring"));
                    }
                    if (overrideRing == null) {
                        overrideRing = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new net.minecraft.util.ResourceLocation("xat", "dwarf_ring"));
                    }
                    if (overrideRing != null && baublesHandler.getSlots() > 0) {
                        ItemStack ringStack = new ItemStack(overrideRing);
                        baublesHandler.setStackInSlot(0, ringStack);
                        safeOnEquip(ringStack, player);
                    }
                }
            }
        }
        player.clearActivePotions();
        applyNormieTransformation(player);
        if (!player.isCreative() && !player.isSpectator()) {
            player.capabilities.isFlying = false;
            player.capabilities.allowFlying = false;
            player.sendPlayerAbilities();
        }
    }

    public static void applyNormieTransformation(EntityPlayerMP player) {
        try {
            net.minecraft.potion.Potion normiePotion = null;
            for (net.minecraft.potion.Potion potion : net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS) {
                net.minecraft.util.ResourceLocation regName = potion.getRegistryName();
                if (regName != null) {
                    String path = regName.toString().toLowerCase();
                    if (path.contains("normie") || path.contains("human_transformation") || path.contains("goblin_transformation")) {
                        normiePotion = potion;
                        break;
                    }
                }
            }
            if (normiePotion != null) {
                player.addPotionEffect(new PotionEffect(normiePotion, 120000, 0, false, false));
            }
        } catch (Throwable ignored) {}
    }

    public static void removeNormieTransformation(EntityPlayerMP player) {
        try {
            for (net.minecraft.potion.Potion potion : net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS) {
                net.minecraft.util.ResourceLocation regName = potion.getRegistryName();
                if (regName != null) {
                    String path = regName.toString().toLowerCase();
                    if (path.contains("normie") || path.contains("human_transformation") || path.contains("goblin_transformation")) {
                        if (player.isPotionActive(potion)) {
                            player.removePotionEffect(potion);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void safeOnUnequip(ItemStack stack, EntityPlayerMP player) {
        if (stack == null || stack.isEmpty()) return;
        try {
            for (java.lang.reflect.Method m : stack.getItem().getClass().getMethods()) {
                if (m.getName().equals("onUnequip") && m.getParameterTypes().length == 2) {
                    m.invoke(stack.getItem(), stack, player);
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void safeOnEquip(ItemStack stack, EntityPlayerMP player) {
        if (stack == null || stack.isEmpty()) return;
        try {
            for (java.lang.reflect.Method m : stack.getItem().getClass().getMethods()) {
                if (m.getName().equals("onEquip") && m.getParameterTypes().length == 2) {
                    m.invoke(stack.getItem(), stack, player);
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Wipe a player's entire inventory, armor, and offhand, and clear baubles. */
    public static void clearInventory(EntityPlayerMP player) {
        for (int i = 0; i < 36; i++) {
            player.inventory.setInventorySlotContents(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < 4; i++) player.inventory.armorInventory.set(i, ItemStack.EMPTY);
        player.inventory.offHandInventory.set(0, ItemStack.EMPTY);
        
        clearBaubles(player);
    }

    /**
     * Write a SavedKit's items into a player's inventory.
     * Copies each stack so the stored kit is never mutated.
     */
    public static void applyKit(EntityPlayerMP player, DuelData.SavedKit kit) {
        for (int i = 0; i < 36; i++) {
            ItemStack s = (kit.inventory != null && i < kit.inventory.length) ? kit.inventory[i] : null;
            player.inventory.setInventorySlotContents(i,
                    (s != null && !s.isEmpty()) ? s.copy() : ItemStack.EMPTY);
        }
        for (int i = 0; i < 4; i++) {
            ItemStack s = (kit.armor != null && i < kit.armor.length) ? kit.armor[i] : null;
            player.inventory.armorInventory.set(i,
                    (s != null && !s.isEmpty()) ? s.copy() : ItemStack.EMPTY);
        }
        ItemStack oh = kit.offhand;
        player.inventory.offHandInventory.set(0,
                (oh != null && !oh.isEmpty()) ? oh.copy() : ItemStack.EMPTY);

        player.inventoryContainer.detectAndSendChanges();
    }

    /**
     * Restore a player's inventory + armor + offhand from a previously saved state.
     * Does NOT teleport — caller is responsible for that.
     */
    public static void restoreInventory(EntityPlayerMP player, DuelData.PlayerSaveState state) {
        for (int i = 0; i < 36; i++) {
            ItemStack s = (state.inventory != null) ? state.inventory[i] : null;
            player.inventory.setInventorySlotContents(i,
                    (s != null && !s.isEmpty()) ? s.copy() : ItemStack.EMPTY);
        }
        for (int i = 0; i < 4; i++) {
            ItemStack s = (state.armor != null) ? state.armor[i] : null;
            player.inventory.armorInventory.set(i,
                    (s != null && !s.isEmpty()) ? s.copy() : ItemStack.EMPTY);
        }
        ItemStack oh = state.offhand;
        player.inventory.offHandInventory.set(0,
                (oh != null && !oh.isEmpty()) ? oh.copy() : ItemStack.EMPTY);

        if (Loader.isModLoaded("baubles")) {
            baubles.api.cap.IBaublesItemHandler baublesHandler = baubles.api.BaublesApi.getBaublesHandler(player);
            if (baublesHandler != null) {
                // Unequip whatever is currently in baubles slots (e.g. override ring)
                for (int i = 0; i < baublesHandler.getSlots(); i++) {
                    ItemStack current = baublesHandler.getStackInSlot(i);
                    if (!current.isEmpty()) {
                        safeOnUnequip(current, player);
                        baublesHandler.setStackInSlot(i, ItemStack.EMPTY);
                    }
                }
                // Restore original baubles
                if (state.baubles != null) {
                    for (int i = 0; i < baublesHandler.getSlots() && i < state.baubles.length; i++) {
                        ItemStack b = state.baubles[i];
                        ItemStack newStack = (b != null && !b.isEmpty()) ? b.copy() : ItemStack.EMPTY;
                        baublesHandler.setStackInSlot(i, newStack);
                        if (!newStack.isEmpty()) {
                            safeOnEquip(newStack, player);
                        }
                    }
                }
            }
        }
        
        player.clearActivePotions();
        removeNormieTransformation(player);
        if (state.potions != null) {
            for (PotionEffect pe : state.potions) {
                player.addPotionEffect(new PotionEffect(pe));
            }
        }

        player.inventoryContainer.detectAndSendChanges();
    }

    // ── Messaging helper shared by DuelManager, DuelGui, CommandArena ────────

    public static void msg(EntityPlayerMP player, TextFormatting colour, String text) {
        player.sendMessage(new TextComponentString(colour + text));
    }
}
