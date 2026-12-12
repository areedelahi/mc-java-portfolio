package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockMovableComponentWrapper {

    public BedrockBlockMovableComponentWrapper() {}

    @HostAccess.Export
    public Object movementType() {
        throw new UnsupportedOperationException("BlockMovableComponent.movementType not implemented");
    }

    @HostAccess.Export
    public Object stickyType() {
        throw new UnsupportedOperationException("BlockMovableComponent.stickyType not implemented");
    }
}
