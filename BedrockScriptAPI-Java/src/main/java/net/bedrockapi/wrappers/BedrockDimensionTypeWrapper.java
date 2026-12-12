package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDimensionTypeWrapper {

    public BedrockDimensionTypeWrapper() {}

    @HostAccess.Export
    public String typeId() {
        throw new UnsupportedOperationException("DimensionType.typeId not implemented");
    }
}
