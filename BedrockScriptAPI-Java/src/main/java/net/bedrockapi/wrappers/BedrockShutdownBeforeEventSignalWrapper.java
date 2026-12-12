package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockShutdownBeforeEventSignalWrapper {

    public BedrockShutdownBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ShutdownBeforeEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ShutdownBeforeEventSignal.unsubscribe not implemented");
    }
}
