package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLocatorBarWrapper {

    public BedrockLocatorBarWrapper() {}

    @HostAccess.Export
    public double count() {
        throw new UnsupportedOperationException("LocatorBar.count not implemented");
    }

    @HostAccess.Export
    public double maxCount() {
        throw new UnsupportedOperationException("LocatorBar.maxCount not implemented");
    }

    @HostAccess.Export
    public void addWaypoint(Object waypoint) {
        throw new UnsupportedOperationException("LocatorBar.addWaypoint not implemented");
    }

    @HostAccess.Export
    public Object getAllWaypoints() {
        throw new UnsupportedOperationException("LocatorBar.getAllWaypoints not implemented");
    }

    @HostAccess.Export
    public boolean hasWaypoint(Object waypoint) {
        throw new UnsupportedOperationException("LocatorBar.hasWaypoint not implemented");
    }

    @HostAccess.Export
    public void removeAllWaypoints() {
        throw new UnsupportedOperationException("LocatorBar.removeAllWaypoints not implemented");
    }

    @HostAccess.Export
    public void removeWaypoint(Object waypoint) {
        throw new UnsupportedOperationException("LocatorBar.removeWaypoint not implemented");
    }
}
