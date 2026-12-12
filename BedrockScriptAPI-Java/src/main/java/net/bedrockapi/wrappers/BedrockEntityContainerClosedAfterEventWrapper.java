package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityContainerClosedAfterEventWrapper {

    public BedrockEntityContainerClosedAfterEventWrapper() {}

    @HostAccess.Export
    public Object closeSource() {
        throw new UnsupportedOperationException("EntityContainerClosedAfterEvent.closeSource not implemented");
    }

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityContainerClosedAfterEvent.entity not implemented");
    }
}
