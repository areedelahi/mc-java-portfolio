package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockWaypointWrapper {

    public BedrockWaypointWrapper() {}

    @HostAccess.Export
    public boolean isEnabled() {
        throw new UnsupportedOperationException("Waypoint.isEnabled not implemented");
    }

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("Waypoint.isValid not implemented");
    }

    @HostAccess.Export
    public Object textureSelector() {
        throw new UnsupportedOperationException("Waypoint.textureSelector not implemented");
    }

    @HostAccess.Export
    public Object getDimensionLocation() {
        throw new UnsupportedOperationException("Waypoint.getDimensionLocation not implemented");
    }

    @HostAccess.Export
    public void remove() {
        throw new UnsupportedOperationException("Waypoint.remove not implemented");
    }
}
