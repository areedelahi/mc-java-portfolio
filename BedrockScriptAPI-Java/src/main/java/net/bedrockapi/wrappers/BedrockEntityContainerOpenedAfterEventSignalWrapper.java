package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityContainerOpenedAfterEventSignalWrapper {

    public BedrockEntityContainerOpenedAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EntityContainerOpenedAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityContainerOpenedAfterEventSignal.unsubscribe not implemented");
    }
}
