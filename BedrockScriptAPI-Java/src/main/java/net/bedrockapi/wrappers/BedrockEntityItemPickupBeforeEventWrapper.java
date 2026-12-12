package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemPickupBeforeEventWrapper {

    public BedrockEntityItemPickupBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("EntityItemPickupBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityItemPickupBeforeEvent.entity not implemented");
    }

    @HostAccess.Export
    public Object item() {
        throw new UnsupportedOperationException("EntityItemPickupBeforeEvent.item not implemented");
    }
}
