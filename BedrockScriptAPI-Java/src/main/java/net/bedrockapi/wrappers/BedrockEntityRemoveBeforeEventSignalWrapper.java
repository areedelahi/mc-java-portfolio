package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityRemoveBeforeEventSignalWrapper {

    public BedrockEntityRemoveBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("EntityRemoveBeforeEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityRemoveBeforeEventSignal.unsubscribe not implemented");
    }
}
