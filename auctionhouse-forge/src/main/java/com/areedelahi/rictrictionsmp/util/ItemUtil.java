/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.util.EnumHand
 *  net.minecraft.util.NonNullList
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.items.IItemHandler
 *  net.minecraftforge.items.ItemHandlerHelper
 */
package com.areedelahi.rictrictionsmp.util;

import com.areedelahi.rictrictionsmp.util.BaublesHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

public final class ItemUtil {
    private ItemUtil() {
    }

    public static boolean matchesItemId(ItemStack stack, String itemId) {
        if (stack.isEmpty() || itemId == null || itemId.isEmpty()) {
            return false;
        }
        ResourceLocation registryName = stack.getItem().getRegistryName();
        if (registryName == null) {
            return false;
        }
        String normalized = itemId.toLowerCase(Locale.ROOT);
        String full = registryName.toString().toLowerCase(Locale.ROOT);
        if (full.equals(normalized)) {
            return true;
        }
        int colon = normalized.indexOf(58);
        if (colon < 0) {
            return registryName.getResourcePath().equalsIgnoreCase(normalized);
        }
        return false;
    }

    public static int countItem(EntityPlayer player, String itemId) {
        int total = 0;
        for (ItemStack stack : ItemUtil.getAllPlayerStacks(player)) {
            if (!ItemUtil.matchesItemId(stack, itemId)) continue;
            total += stack.getCount();
        }
        return total;
    }

    public static void removeAllItems(EntityPlayer player, String itemId) {
        for (int slot = 0; slot < player.inventory.getSizeInventory(); ++slot) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (!ItemUtil.matchesItemId(stack, itemId)) continue;
            player.inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
        }
        ItemStack offhand = player.getHeldItemOffhand();
        if (ItemUtil.matchesItemId(offhand, itemId)) {
            player.setHeldItem(EnumHand.OFF_HAND, ItemStack.EMPTY);
        }
        ItemUtil.removeFromBaubles(player, itemId);
    }

    public static void destroyCurseItems(EntityPlayer player, List<String> curseItemIds) {
        for (String itemId : curseItemIds) {
            ItemUtil.removeAllItems(player, itemId);
        }
    }

    public static List<ItemStack> getAllPlayerStacks(EntityPlayer player) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        for (int slot = 0; slot < player.inventory.getSizeInventory(); ++slot) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            stacks.add(stack);
        }
        ItemStack offhand = player.getHeldItemOffhand();
        if (!offhand.isEmpty()) {
            stacks.add(offhand);
        }
        stacks.addAll(ItemUtil.getBaubleStacks(player));
        return stacks;
    }

    private static void removeFromBaubles(EntityPlayer player, String itemId) {
        IItemHandler handler = BaublesHelper.getBaublesHandler(player);
        if (handler == null) {
            return;
        }
        for (int slot = 0; slot < handler.getSlots(); ++slot) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!ItemUtil.matchesItemId(stack, itemId)) continue;
            handler.extractItem(slot, stack.getCount(), false);
        }
    }

    private static List<ItemStack> getBaubleStacks(EntityPlayer player) {
        ArrayList<ItemStack> stacks = new ArrayList<ItemStack>();
        IItemHandler handler = BaublesHelper.getBaublesHandler(player);
        if (handler == null) {
            return stacks;
        }
        for (int slot = 0; slot < handler.getSlots(); ++slot) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            stacks.add(stack);
        }
        return stacks;
    }

    public static ItemStack createStackFromId(String itemId, int count) {
        if (itemId == null || itemId.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ResourceLocation location = new ResourceLocation(itemId.contains(":") ? itemId : "minecraft:" + itemId);
        Item item = (Item)Item.REGISTRY.getObject(location);
        if (item == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, count);
    }

    public static String getItemId(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem().getRegistryName() == null) {
            return "";
        }
        return stack.getItem().getRegistryName().toString();
    }

    public static NonNullList<ItemStack> flattenInventory(EntityPlayer player, boolean includeShulkers) {
        NonNullList flattened = NonNullList.create();
        for (ItemStack stack : ItemUtil.getAllPlayerStacks(player)) {
            if (includeShulkers && ItemUtil.isShulkerBox(stack)) {
                flattened.addAll(ItemUtil.extractShulkerContents(stack));
                continue;
            }
            flattened.add((Object)stack.copy());
        }
        return flattened;
    }

    private static boolean isShulkerBox(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTagCompound()) {
            return false;
        }
        ResourceLocation name = stack.getItem().getRegistryName();
        return name != null && name.getResourcePath().contains("shulker_box");
    }

    private static List<ItemStack> extractShulkerContents(ItemStack shulkerStack) {
        ArrayList<ItemStack> contents = new ArrayList<ItemStack>();
        NBTTagCompound tag = shulkerStack.getTagCompound();
        if (tag == null || !tag.hasKey("BlockEntityTag")) {
            return contents;
        }
        NBTTagCompound blockEntity = tag.getCompoundTag("BlockEntityTag");
        if (!blockEntity.hasKey("Items")) {
            return contents;
        }
        NBTTagList items = blockEntity.getTagList("Items", 10);
        for (int i = 0; i < items.tagCount(); ++i) {
            ItemStack inner = new ItemStack(items.getCompoundTagAt(i));
            if (inner.isEmpty()) continue;
            contents.add(inner);
        }
        return contents;
    }

    public static int countMatchingStacks(EntityPlayer player, ItemStack target, boolean includeShulkers) {
        if (target.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : ItemUtil.getAllPlayerStacks(player)) {
            if (!ItemUtil.matchesStack(stack, target)) continue;
            total += stack.getCount();
        }
        if (includeShulkers) {
            for (ItemStack stack : ItemUtil.getAllPlayerStacks(player)) {
                if (!ItemUtil.isShulkerBox(stack)) continue;
                for (ItemStack inner : ItemUtil.extractShulkerContents(stack)) {
                    if (!ItemUtil.matchesStack(inner, target)) continue;
                    total += inner.getCount();
                }
            }
        }
        return total;
    }

    public static int removeMatchingStacks(EntityPlayer player, ItemStack target, int amount, boolean includeShulkers) {
        int remaining = amount;
        for (int slot = 0; slot < player.inventory.getSizeInventory() && remaining > 0; ++slot) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (stack.isEmpty() || !ItemUtil.matchesStack(stack, target)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            if (stack.getCount() <= 0) {
                player.inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
            }
            remaining -= taken;
        }
        ItemStack offhand = player.getHeldItemOffhand();
        if (remaining > 0 && ItemUtil.matchesStack(offhand, target)) {
            int taken = Math.min(remaining, offhand.getCount());
            offhand.shrink(taken);
            if (offhand.getCount() <= 0) {
                player.setHeldItem(EnumHand.OFF_HAND, ItemStack.EMPTY);
            }
            remaining -= taken;
        }
        if (includeShulkers && remaining > 0) {
            remaining -= ItemUtil.removeFromShulkers(player, target, remaining);
        }
        remaining = ItemUtil.removeFromBaublesMatching(player, target, remaining);
        return amount - remaining;
    }

    private static int removeFromShulkers(EntityPlayer player, ItemStack target, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.inventory.getSizeInventory() && remaining > 0; ++slot) {
            ItemStack stack = player.inventory.getStackInSlot(slot);
            if (!ItemUtil.isShulkerBox(stack)) continue;
            remaining -= ItemUtil.removeFromShulkerStack(stack, target, remaining);
            if (stack.getCount() > 0) continue;
            player.inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
        }
        return amount - remaining;
    }

    private static int removeFromShulkerStack(ItemStack shulkerStack, ItemStack target, int amount) {
        NBTTagCompound blockEntity;
        NBTTagCompound tag = shulkerStack.getTagCompound();
        if (tag == null) {
            return 0;
        }
        if (!tag.hasKey("BlockEntityTag")) {
            tag.setTag("BlockEntityTag", (NBTBase)new NBTTagCompound());
        }
        if (!(blockEntity = tag.getCompoundTag("BlockEntityTag")).hasKey("Items")) {
            blockEntity.setTag("Items", (NBTBase)new NBTTagList());
        }
        NBTTagList items = blockEntity.getTagList("Items", 10);
        int remaining = amount;
        for (int i = 0; i < items.tagCount() && remaining > 0; ++i) {
            ItemStack inner = new ItemStack(items.getCompoundTagAt(i));
            if (!ItemUtil.matchesStack(inner, target)) continue;
            int taken = Math.min(remaining, inner.getCount());
            inner.shrink(taken);
            remaining -= taken;
            if (inner.getCount() <= 0) {
                items.removeTag(i);
                --i;
                continue;
            }
            items.set(i, (NBTBase)inner.writeToNBT(new NBTTagCompound()));
        }
        return amount - remaining;
    }

    private static int removeFromBaublesMatching(EntityPlayer player, ItemStack target, int amount) {
        IItemHandler handler = BaublesHelper.getBaublesHandler(player);
        if (handler == null || amount <= 0) {
            return amount;
        }
        int remaining = amount;
        for (int slot = 0; slot < handler.getSlots() && remaining > 0; ++slot) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!ItemUtil.matchesStack(stack, target)) continue;
            int taken = Math.min(remaining, stack.getCount());
            handler.extractItem(slot, taken, false);
            remaining -= taken;
        }
        return remaining;
    }

    private static boolean matchesStack(ItemStack stack, ItemStack target) {
        return !stack.isEmpty() && ItemHandlerHelper.canItemStacksStack((ItemStack)stack, (ItemStack)target);
    }

    public static int consumeMatchingStacks(NonNullList<ItemStack> source, ItemStack target, int amount) {
        int remaining = amount;
        for (int i = 0; i < source.size() && remaining > 0; ++i) {
            ItemStack stack = (ItemStack)source.get(i);
            if (stack.isEmpty() || !ItemHandlerHelper.canItemStacksStack((ItemStack)stack, (ItemStack)target)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            if (stack.getCount() <= 0) {
                source.set(i, ItemStack.EMPTY);
            }
            remaining -= taken;
        }
        return amount - remaining;
    }
}

