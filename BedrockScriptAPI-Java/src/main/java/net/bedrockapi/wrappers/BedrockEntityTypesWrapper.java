package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityTypesWrapper {

    public final java.lang.Object dummy;

    public BedrockEntityTypesWrapper(java.lang.Object dummy) {
        this.dummy = dummy;
    }

    @HostAccess.Export
    public Object get(String identifier) {
        throw new UnsupportedOperationException("EntityTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.stream().map(e -> new BedrockEntityTypeWrapper(e)).toList();
    }
}
