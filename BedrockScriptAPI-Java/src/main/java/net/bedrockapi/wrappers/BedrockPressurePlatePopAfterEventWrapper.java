package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPressurePlatePopAfterEventWrapper {

    public BedrockPressurePlatePopAfterEventWrapper() {}

    @HostAccess.Export
    public double previousRedstonePower() {
        throw new UnsupportedOperationException("PressurePlatePopAfterEvent.previousRedstonePower not implemented");
    }

    @HostAccess.Export
    public double redstonePower() {
        throw new UnsupportedOperationException("PressurePlatePopAfterEvent.redstonePower not implemented");
    }
}
