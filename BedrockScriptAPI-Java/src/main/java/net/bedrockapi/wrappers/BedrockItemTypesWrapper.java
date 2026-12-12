package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemTypesWrapper {

    public final java.lang.Object dummy;

    public BedrockItemTypesWrapper(java.lang.Object dummy) {
        this.dummy = dummy;
    }

    @HostAccess.Export
    public Object get(String itemId) {
        throw new UnsupportedOperationException("ItemTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().map(i -> new BedrockItemTypeWrapper(i)).toList();
    }
}
