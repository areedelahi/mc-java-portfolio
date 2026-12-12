package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemDropAfterEventWrapper {

    public BedrockEntityItemDropAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityItemDropAfterEvent.entity not implemented");
    }

    @HostAccess.Export
    public Object items() {
        throw new UnsupportedOperationException("EntityItemDropAfterEvent.items not implemented");
    }
}
