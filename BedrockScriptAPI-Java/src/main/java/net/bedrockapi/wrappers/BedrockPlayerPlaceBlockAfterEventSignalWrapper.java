package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerPlaceBlockAfterEventSignalWrapper {

    public BedrockPlayerPlaceBlockAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerPlaceBlockAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerPlaceBlockAfterEventSignal.unsubscribe not implemented");
    }
}
