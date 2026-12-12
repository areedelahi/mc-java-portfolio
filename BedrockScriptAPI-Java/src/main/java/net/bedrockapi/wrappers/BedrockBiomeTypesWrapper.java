package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBiomeTypesWrapper {

    public final java.lang.Object dummy;

    public BedrockBiomeTypesWrapper(java.lang.Object dummy) {
        this.dummy = dummy;
    }

    @HostAccess.Export
    public Object get(String typeName) {
        throw new UnsupportedOperationException("BiomeTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        throw new UnsupportedOperationException("BiomeTypes.getAll not implemented");
    }
}
