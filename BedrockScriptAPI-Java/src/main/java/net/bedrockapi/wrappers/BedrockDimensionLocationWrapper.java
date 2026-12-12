package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDimensionLocationWrapper {

    public BedrockDimensionLocationWrapper() {}

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("DimensionLocation.dimension not implemented");
    }

    @HostAccess.Export
    public double x() {
        throw new UnsupportedOperationException("DimensionLocation.x not implemented");
    }

    @HostAccess.Export
    public double y() {
        throw new UnsupportedOperationException("DimensionLocation.y not implemented");
    }

    @HostAccess.Export
    public double z() {
        throw new UnsupportedOperationException("DimensionLocation.z not implemented");
    }
}
