package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWaypointTextureBoundsWrapper {

    public BedrockWaypointTextureBoundsWrapper() {}

    @HostAccess.Export
    public double lowerBound() {
        throw new UnsupportedOperationException("WaypointTextureBounds.lowerBound not implemented");
    }

    @HostAccess.Export
    public Object texture() {
        throw new UnsupportedOperationException("WaypointTextureBounds.texture not implemented");
    }
}
