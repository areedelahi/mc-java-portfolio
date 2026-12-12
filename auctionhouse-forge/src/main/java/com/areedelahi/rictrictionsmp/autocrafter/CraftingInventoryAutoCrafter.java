package com.areedelahi.rictrictionsmp.autocrafter;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;

public class CraftingInventoryAutoCrafter extends InventoryCrafting {

    private final NonNullList<ItemStack> source;

    public CraftingInventoryAutoCrafter(NonNullList<ItemStack> source) {
        super(new Container() {
            @Override
            public boolean canInteractWith(EntityPlayer player) { return false; }
        }, 3, 3);
        this.source = source;
        for (int i = 0; i < 9; i++) {
            setInventorySlotContents(i, source.get(i));
        }
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return source.get(index);
    }
}
