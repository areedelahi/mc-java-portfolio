package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInputModeChangeAfterEventWrapper {

    public BedrockPlayerInputModeChangeAfterEventWrapper() {}

    @HostAccess.Export
    public Object newInputModeUsed() {
        throw new UnsupportedOperationException("PlayerInputModeChangeAfterEvent.newInputModeUsed not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInputModeChangeAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public Object previousInputModeUsed() {
        throw new UnsupportedOperationException("PlayerInputModeChangeAfterEvent.previousInputModeUsed not implemented");
    }
}
