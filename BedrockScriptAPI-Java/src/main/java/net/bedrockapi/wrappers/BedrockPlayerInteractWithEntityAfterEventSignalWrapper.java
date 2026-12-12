package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithEntityAfterEventSignalWrapper {

    public BedrockPlayerInteractWithEntityAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerInteractWithEntityAfterEventSignal.unsubscribe not implemented");
    }
}
