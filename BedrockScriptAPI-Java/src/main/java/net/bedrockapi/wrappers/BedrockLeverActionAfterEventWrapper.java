package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLeverActionAfterEventWrapper {

    public BedrockLeverActionAfterEventWrapper() {}

    @HostAccess.Export
    public boolean isPowered() {
        throw new UnsupportedOperationException("LeverActionAfterEvent.isPowered not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("LeverActionAfterEvent.player not implemented");
    }
}
