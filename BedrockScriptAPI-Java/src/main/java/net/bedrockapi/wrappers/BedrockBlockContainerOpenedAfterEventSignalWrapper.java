package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockContainerOpenedAfterEventSignalWrapper {

    public BedrockBlockContainerOpenedAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("BlockContainerOpenedAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("BlockContainerOpenedAfterEventSignal.unsubscribe not implemented");
    }
}
