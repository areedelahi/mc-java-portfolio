package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDimensionRegistryWrapper {

    public BedrockDimensionRegistryWrapper() {}

    @HostAccess.Export
    public void registerCustomDimension(String typeId) {
        throw new UnsupportedOperationException("DimensionRegistry.registerCustomDimension not implemented");
    }
}
