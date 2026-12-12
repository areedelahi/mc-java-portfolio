package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityContainerClosedAfterEventSignalWrapper {

    public BedrockEntityContainerClosedAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EntityContainerClosedAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityContainerClosedAfterEventSignal.unsubscribe not implemented");
    }
}
