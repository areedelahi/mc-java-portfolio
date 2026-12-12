package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithBlockAfterEventSignalWrapper {

    public BedrockPlayerInteractWithBlockAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEventSignal.unsubscribe not implemented");
    }
}
