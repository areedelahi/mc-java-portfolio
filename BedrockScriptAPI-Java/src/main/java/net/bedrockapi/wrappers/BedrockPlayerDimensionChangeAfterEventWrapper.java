package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerDimensionChangeAfterEventWrapper {

    public BedrockPlayerDimensionChangeAfterEventWrapper() {}

    @HostAccess.Export
    public Object fromDimension() {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEvent.fromDimension not implemented");
    }

    @HostAccess.Export
    public Object fromLocation() {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEvent.fromLocation not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public Object toDimension() {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEvent.toDimension not implemented");
    }

    @HostAccess.Export
    public Object toLocation() {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEvent.toLocation not implemented");
    }
}
