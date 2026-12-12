package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockContainerWrapper {

    public final net.minecraft.world.Container container;

    public BedrockContainerWrapper(net.minecraft.world.Container container) {
        this.container = container;
    }

    @HostAccess.Export
    public int size() {
        return this.container.getContainerSize();
    }

    @HostAccess.Export
    public int emptySlotsCount() {
        int empty = 0;
        for (int i = 0; i < this.container.getContainerSize(); i++) {
            if (this.container.getItem(i).isEmpty()) empty++;
        }
        return empty;
    }

    @HostAccess.Export
    public Object getItem(int slot) {
        if (slot < 0 || slot >= this.container.getContainerSize()) return null;
        net.minecraft.world.item.ItemStack stack = this.container.getItem(slot);
        return stack.isEmpty() ? null : new BedrockItemStackWrapper(stack);
    }

    @HostAccess.Export
    public void setItem(int slot, Object itemStack) {
        if (slot < 0 || slot >= this.container.getContainerSize()) return;
        if (itemStack instanceof BedrockItemStackWrapper wrapper) {
            this.container.setItem(slot, wrapper.minecraftStack.copy());
        } else if (itemStack == null) {
            this.container.setItem(slot, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    @HostAccess.Export
    public void addItem(Object itemStack) {
        if (itemStack instanceof BedrockItemStackWrapper wrapper) {
            net.minecraft.world.item.ItemStack toAdd = wrapper.minecraftStack.copy();
            for (int i = 0; i < this.container.getContainerSize(); i++) {
                if (this.container.getItem(i).isEmpty()) {
                    this.container.setItem(i, toAdd);
                    break;
                }
            }
        }
    }

    @HostAccess.Export
    public void clearAll() {
        this.container.clearContent();
    }

    @HostAccess.Export
    public void swapItems(int slotA, int slotB) {
        if (slotA < 0 || slotA >= this.container.getContainerSize()) return;
        if (slotB < 0 || slotB >= this.container.getContainerSize()) return;
        net.minecraft.world.item.ItemStack stackA = this.container.getItem(slotA).copy();
        net.minecraft.world.item.ItemStack stackB = this.container.getItem(slotB).copy();
        this.container.setItem(slotA, stackB);
        this.container.setItem(slotB, stackA);
    }
}
