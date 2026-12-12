package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLocationWaypointWrapper {

    public BedrockLocationWaypointWrapper() {}

    @HostAccess.Export
    public void setDimensionLocation(Object dimensionLocation) {
        throw new UnsupportedOperationException("LocationWaypoint.setDimensionLocation not implemented");
    }
}
