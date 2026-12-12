package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityContainerOpenedAfterEventWrapper {

    public BedrockEntityContainerOpenedAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityContainerOpenedAfterEvent.entity not implemented");
    }

    @HostAccess.Export
    public Object openSource() {
        throw new UnsupportedOperationException("EntityContainerOpenedAfterEvent.openSource not implemented");
    }
}
