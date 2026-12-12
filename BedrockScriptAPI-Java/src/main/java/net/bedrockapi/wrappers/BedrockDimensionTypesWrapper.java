package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDimensionTypesWrapper {

    public BedrockDimensionTypesWrapper() {}

    @HostAccess.Export
    public Object get(String dimensionTypeId) {
        throw new UnsupportedOperationException("DimensionTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        throw new UnsupportedOperationException("DimensionTypes.getAll not implemented");
    }
}
