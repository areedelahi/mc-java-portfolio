package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityTameableComponentWrapper {

    public BedrockEntityTameableComponentWrapper() {}

    @HostAccess.Export
    public Object getTameItems() {
        throw new UnsupportedOperationException("EntityTameableComponent.getTameItems not implemented");
    }

    @HostAccess.Export
    public boolean isTamed() {
        throw new UnsupportedOperationException("EntityTameableComponent.isTamed not implemented");
    }

    @HostAccess.Export
    public double probability() {
        throw new UnsupportedOperationException("EntityTameableComponent.probability not implemented");
    }

    @HostAccess.Export
    public boolean tame(Object player) {
        throw new UnsupportedOperationException("EntityTameableComponent.tame not implemented");
    }
}
