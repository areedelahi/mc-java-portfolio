package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithBlockBeforeEventSignalWrapper {

    public BedrockPlayerInteractWithBlockBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEventSignal.unsubscribe not implemented");
    }
}
