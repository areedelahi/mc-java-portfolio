package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockTypesWrapper {

    public final java.lang.Object dummy;

    public BedrockBlockTypesWrapper(java.lang.Object dummy) {
        this.dummy = dummy;
    }

    @HostAccess.Export
    public Object get(String typeName) {
        throw new UnsupportedOperationException("BlockTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        return net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream().map(b -> new BedrockBlockTypeWrapper(b)).toList();
    }
}
