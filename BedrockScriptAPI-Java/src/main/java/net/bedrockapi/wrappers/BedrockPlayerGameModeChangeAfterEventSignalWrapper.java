package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerGameModeChangeAfterEventSignalWrapper {

    public BedrockPlayerGameModeChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerGameModeChangeAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerGameModeChangeAfterEventSignal.unsubscribe not implemented");
    }
}
