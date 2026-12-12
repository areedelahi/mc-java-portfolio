package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerLeaveBeforeEventSignalWrapper {

    public BedrockPlayerLeaveBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerLeaveBeforeEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerLeaveBeforeEventSignal.unsubscribe not implemented");
    }
}
