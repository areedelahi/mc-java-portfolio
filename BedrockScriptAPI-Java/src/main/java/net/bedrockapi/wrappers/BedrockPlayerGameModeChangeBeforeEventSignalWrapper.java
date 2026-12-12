package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerGameModeChangeBeforeEventSignalWrapper {

    public BedrockPlayerGameModeChangeBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerGameModeChangeBeforeEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerGameModeChangeBeforeEventSignal.unsubscribe not implemented");
    }
}
