package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentRedstoneUpdateEventWrapper {

    public BedrockBlockComponentRedstoneUpdateEventWrapper() {}

    @HostAccess.Export
    public double powerLevel() {
        throw new UnsupportedOperationException("BlockComponentRedstoneUpdateEvent.powerLevel not implemented");
    }

    @HostAccess.Export
    public double previousPowerLevel() {
        throw new UnsupportedOperationException("BlockComponentRedstoneUpdateEvent.previousPowerLevel not implemented");
    }
}
