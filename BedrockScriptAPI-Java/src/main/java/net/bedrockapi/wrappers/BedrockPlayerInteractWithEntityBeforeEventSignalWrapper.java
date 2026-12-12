package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithEntityBeforeEventSignalWrapper {

    public BedrockPlayerInteractWithEntityBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityBeforeEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerInteractWithEntityBeforeEventSignal.unsubscribe not implemented");
    }
}
