package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSeatWrapper {

    public BedrockSeatWrapper() {}

    @HostAccess.Export
    public double lockRiderRotation() {
        throw new UnsupportedOperationException("Seat.lockRiderRotation not implemented");
    }

    @HostAccess.Export
    public double maxRiderCount() {
        throw new UnsupportedOperationException("Seat.maxRiderCount not implemented");
    }

    @HostAccess.Export
    public double minRiderCount() {
        throw new UnsupportedOperationException("Seat.minRiderCount not implemented");
    }

    @HostAccess.Export
    public Object position() {
        throw new UnsupportedOperationException("Seat.position not implemented");
    }

    @HostAccess.Export
    public double seatRotation() {
        throw new UnsupportedOperationException("Seat.seatRotation not implemented");
    }
}
