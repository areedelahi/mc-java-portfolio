package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerDimensionChangeAfterEventSignalWrapper {

    public BedrockPlayerDimensionChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerDimensionChangeAfterEventSignal.unsubscribe not implemented");
    }
}
