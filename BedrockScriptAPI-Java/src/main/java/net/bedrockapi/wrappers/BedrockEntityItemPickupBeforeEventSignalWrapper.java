package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemPickupBeforeEventSignalWrapper {

    public BedrockEntityItemPickupBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EntityItemPickupBeforeEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityItemPickupBeforeEventSignal.unsubscribe not implemented");
    }
}
