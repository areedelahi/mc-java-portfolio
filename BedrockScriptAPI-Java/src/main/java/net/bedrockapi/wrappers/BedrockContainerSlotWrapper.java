package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockContainerSlotWrapper {

    public final net.minecraft.world.Container container;
    public final int slot;

    public BedrockContainerSlotWrapper(net.minecraft.world.Container container, int slot) {
        this.container = container;
        this.slot = slot;
    }

    private net.minecraft.world.item.ItemStack getStack() {
        return this.container.getItem(this.slot);
    }

    @HostAccess.Export
    public double amount() {
        return getStack().getCount();
    }

    @HostAccess.Export
    public boolean isStackable() {
        return getStack().isStackable();
    }

    @HostAccess.Export
    public boolean isValid() {
        return this.slot >= 0 && this.slot < this.container.getContainerSize();
    }

    @HostAccess.Export
    public boolean keepOnDeath() {
        throw new UnsupportedOperationException("ContainerSlot API not implemented");
    }

    @HostAccess.Export
    public Object lockMode() {
        throw new UnsupportedOperationException("ContainerSlot.lockMode not implemented");
    }

    @HostAccess.Export
    public double maxAmount() {
        return getStack().getMaxStackSize();
    }

    @HostAccess.Export
    public String typeId() {
        if (getStack().isEmpty()) return "minecraft:air";
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(getStack().getItem()).toString();
    }

    @HostAccess.Export
    public void clearDynamicProperties() {
        throw new UnsupportedOperationException("Dynamic properties are not natively supported by this bridge");
    }

    @HostAccess.Export
    public Object getCanDestroy() {
        throw new UnsupportedOperationException("ContainerSlot.getCanDestroy not implemented");
    }

    @HostAccess.Export
    public Object getCanPlaceOn() {
        throw new UnsupportedOperationException("ContainerSlot.getCanPlaceOn not implemented");
    }

    @HostAccess.Export
    public String getDynamicProperty(String identifier) {
        throw new UnsupportedOperationException("Dynamic properties are not natively supported by this bridge");
    }

    @HostAccess.Export
    public Object getDynamicPropertyIds() {
        throw new UnsupportedOperationException("Dynamic properties are not natively supported by this bridge");
    }

    @HostAccess.Export
    public double getDynamicPropertyTotalByteCount() {
        throw new UnsupportedOperationException("ContainerSlot.getDynamicPropertyTotalByteCount not implemented");
    }

    @HostAccess.Export
    public Object getItem() {
        if (getStack().isEmpty()) return null;
        return new BedrockItemStackWrapper(getStack().copy());
    }

    @HostAccess.Export
    public Object getLore() {
        if (getStack().isEmpty()) return new String[0];
        net.minecraft.world.item.component.ItemLore lore = getStack().get(net.minecraft.core.component.DataComponents.LORE);
        if (lore == null) return new String[0];
        return lore.lines().stream().map(c -> c.getString()).toList();
    }

    @HostAccess.Export
    public Object getRawLore() {
        return getLore();
    }

    @HostAccess.Export
    public Object getTags() {
        if (getStack().isEmpty()) return new String[0];
        return getStack().getItem().builtInRegistryHolder().tags().map(t -> t.location().toString()).toArray();
    }

    @HostAccess.Export
    public boolean hasItem() {
        return !getStack().isEmpty();
    }

    @HostAccess.Export
    public boolean hasTag(String tag) {
        if (getStack().isEmpty()) return false;
        return getStack().getItem().builtInRegistryHolder().tags().anyMatch(t -> t.location().toString().equals(tag));
    }

    @HostAccess.Export
    public boolean isStackableWith(Object itemStack) {
        if (itemStack instanceof BedrockItemStackWrapper wrapper) {
            return net.minecraft.world.item.ItemStack.matches(getStack(), wrapper.minecraftStack);
        }
        return false;
    }

    @HostAccess.Export
    public void setCanDestroy(Object blockIdentifiers) {
        throw new UnsupportedOperationException("ContainerSlot.setCanDestroy not implemented");
    }

    @HostAccess.Export
    public void setCanPlaceOn(Object blockIdentifiers) {
        throw new UnsupportedOperationException("ContainerSlot.setCanPlaceOn not implemented");
    }

    @HostAccess.Export
    public void setDynamicProperties(Object values) {
        throw new UnsupportedOperationException("ContainerSlot.setDynamicProperties not implemented");
    }

    @HostAccess.Export
    public void setDynamicProperty(String identifier, String value) {
        throw new UnsupportedOperationException("Dynamic properties are not natively supported by this bridge");
    }

    @HostAccess.Export
    public void setItem(Object itemStack) {
        if (itemStack instanceof BedrockItemStackWrapper wrapper) {
            this.container.setItem(this.slot, wrapper.minecraftStack.copy());
        } else {
            this.container.setItem(this.slot, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    @HostAccess.Export
    public void setLore(String loreList) {
        if (!getStack().isEmpty()) {
            java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
            for (String line : loreList.split("\n")) {
                lines.add(net.minecraft.network.chat.Component.literal(line));
            }
            net.minecraft.world.item.ItemStack modified = getStack().copy();
            modified.set(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(lines));
            this.container.setItem(this.slot, modified);
        }
    }
}
