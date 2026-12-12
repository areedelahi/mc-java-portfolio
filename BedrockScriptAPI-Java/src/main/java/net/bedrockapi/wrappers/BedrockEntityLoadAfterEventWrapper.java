package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityLoadAfterEventWrapper {

    public BedrockEntityLoadAfterEventWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityLoadAfterEvent.entity not implemented");
    }
}
