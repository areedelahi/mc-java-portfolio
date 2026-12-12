package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTripWireTripAfterEventSignalWrapper {

    public BedrockTripWireTripAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("TripWireTripAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("TripWireTripAfterEventSignal.unsubscribe not implemented");
    }
}
