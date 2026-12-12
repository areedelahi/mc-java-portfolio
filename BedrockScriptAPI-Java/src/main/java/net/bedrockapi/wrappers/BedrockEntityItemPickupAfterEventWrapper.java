package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemPickupAfterEventWrapper {

    public BedrockEntityItemPickupAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityItemPickupAfterEvent.entity not implemented");
    }

    @HostAccess.Export
    public Object items() {
        throw new UnsupportedOperationException("EntityItemPickupAfterEvent.items not implemented");
    }
}
