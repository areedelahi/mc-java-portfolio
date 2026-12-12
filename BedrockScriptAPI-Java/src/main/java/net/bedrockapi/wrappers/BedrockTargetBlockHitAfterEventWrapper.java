package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTargetBlockHitAfterEventWrapper {

    public BedrockTargetBlockHitAfterEventWrapper() {}

    @HostAccess.Export
    public Object hitVector() {
        throw new UnsupportedOperationException("TargetBlockHitAfterEvent.hitVector not implemented");
    }

    @HostAccess.Export
    public double previousRedstonePower() {
        throw new UnsupportedOperationException("TargetBlockHitAfterEvent.previousRedstonePower not implemented");
    }

    @HostAccess.Export
    public double redstonePower() {
        throw new UnsupportedOperationException("TargetBlockHitAfterEvent.redstonePower not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("TargetBlockHitAfterEvent.source not implemented");
    }
}
