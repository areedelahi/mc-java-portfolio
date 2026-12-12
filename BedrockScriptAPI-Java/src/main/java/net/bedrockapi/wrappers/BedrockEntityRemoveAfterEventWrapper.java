package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityRemoveAfterEventWrapper {

    public BedrockEntityRemoveAfterEventWrapper() {}

    @HostAccess.Export
    public String removedEntityId() {
        throw new UnsupportedOperationException("EntityRemoveAfterEvent.removedEntityId not implemented");
    }

    @HostAccess.Export
    public String typeId() {
        throw new UnsupportedOperationException("EntityRemoveAfterEvent.typeId not implemented");
    }
}
