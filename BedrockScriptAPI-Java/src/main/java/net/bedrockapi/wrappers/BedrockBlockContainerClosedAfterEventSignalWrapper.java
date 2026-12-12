package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockContainerClosedAfterEventSignalWrapper {

    public BedrockBlockContainerClosedAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("BlockContainerClosedAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("BlockContainerClosedAfterEventSignal.unsubscribe not implemented");
    }
}
