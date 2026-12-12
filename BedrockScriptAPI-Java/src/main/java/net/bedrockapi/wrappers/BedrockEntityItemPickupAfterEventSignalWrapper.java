package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemPickupAfterEventSignalWrapper {

    public BedrockEntityItemPickupAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EntityItemPickupAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityItemPickupAfterEventSignal.unsubscribe not implemented");
    }
}
