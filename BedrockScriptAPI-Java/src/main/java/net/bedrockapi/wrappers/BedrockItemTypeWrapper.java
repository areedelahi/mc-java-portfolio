package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemTypeWrapper {

    public final net.minecraft.world.item.Item item;

    public BedrockItemTypeWrapper(net.minecraft.world.item.Item item) {
        this.item = item;
    }

    @HostAccess.Export
    public String id() {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this.item).toString();
    }

    @HostAccess.Export
    public String localizationKey() {
        throw new UnsupportedOperationException("ItemType.localizationKey not implemented");
    }
}
