package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class BedrockItemStackWrapper extends BedrockProxyObject {

    public ItemStack minecraftStack;
    private String typeId;
    private int amount;

    // Script constructor
    @HostAccess.Export
    public BedrockItemStackWrapper(String typeId, int amount) {
        this.typeId = typeId;
        this.amount = amount;
        
        Identifier id = Identifier.parse(typeId);
        Item item = BuiltInRegistries.ITEM.getValue(id);
        if (item != null) {
            this.minecraftStack = new ItemStack(item, amount);
        } else {
            // Item fallback
            this.minecraftStack = ItemStack.EMPTY;
        }
    }

    // Wrapper constructor
    public BedrockItemStackWrapper(ItemStack minecraftStack) {
        this.minecraftStack = minecraftStack;
        this.amount = minecraftStack.getCount();
        if (!minecraftStack.isEmpty()) {
            this.typeId = BuiltInRegistries.ITEM.getKey(minecraftStack.getItem()).toString();
        } else {
            this.typeId = "minecraft:air";
        }
    }

    @HostAccess.Export
    public String getTypeId() {
        return this.typeId;
    }

    @HostAccess.Export
    public int getAmount() {
        return this.amount;
    }

    @HostAccess.Export
    public void setAmount(int amount) {
        this.amount = amount;
        if (this.minecraftStack != null && !this.minecraftStack.isEmpty()) {
            this.minecraftStack.setCount(amount);
        }
    }

    @HostAccess.Export
    public Object getComponent(String componentId) {
        // Item components
        return null;
    }

    @HostAccess.Export
    public boolean hasComponent(String componentId) {
        return false;
    }

    public ItemStack getMinecraftItemStack() {
        return this.minecraftStack;
    }
}
