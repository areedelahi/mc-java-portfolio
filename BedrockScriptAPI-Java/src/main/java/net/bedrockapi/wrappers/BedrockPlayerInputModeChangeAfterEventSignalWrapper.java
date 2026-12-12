package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInputModeChangeAfterEventSignalWrapper {

    public BedrockPlayerInputModeChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerInputModeChangeAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerInputModeChangeAfterEventSignal.unsubscribe not implemented");
    }
}
