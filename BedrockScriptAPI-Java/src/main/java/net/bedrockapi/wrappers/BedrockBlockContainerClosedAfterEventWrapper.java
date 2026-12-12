package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockContainerClosedAfterEventWrapper {

    public BedrockBlockContainerClosedAfterEventWrapper() {}

    @HostAccess.Export
    public Object closeSource() {
        throw new UnsupportedOperationException("BlockContainerClosedAfterEvent.closeSource not implemented");
    }
}
