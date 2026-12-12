package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPressurePlatePushAfterEventWrapper {

    public BedrockPressurePlatePushAfterEventWrapper() {}

    @HostAccess.Export
    public double previousRedstonePower() {
        throw new UnsupportedOperationException("PressurePlatePushAfterEvent.previousRedstonePower not implemented");
    }

    @HostAccess.Export
    public double redstonePower() {
        throw new UnsupportedOperationException("PressurePlatePushAfterEvent.redstonePower not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("PressurePlatePushAfterEvent.source not implemented");
    }
}
