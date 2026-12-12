package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityRemoveBeforeEventWrapper {

    public BedrockEntityRemoveBeforeEventWrapper() {}

    @HostAccess.Export
    public Object removedEntity() {
        throw new UnsupportedOperationException("EntityRemoveBeforeEvent.removedEntity not implemented");
    }
}
