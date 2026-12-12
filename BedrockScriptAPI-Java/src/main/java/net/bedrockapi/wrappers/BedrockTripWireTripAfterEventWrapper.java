package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTripWireTripAfterEventWrapper {

    public BedrockTripWireTripAfterEventWrapper() {}

    @HostAccess.Export
    public boolean isPowered() {
        throw new UnsupportedOperationException("TripWireTripAfterEvent.isPowered not implemented");
    }

    @HostAccess.Export
    public Object sources() {
        throw new UnsupportedOperationException("TripWireTripAfterEvent.sources not implemented");
    }
}
