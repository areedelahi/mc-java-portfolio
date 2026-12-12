package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityAgeableComponentWrapper {

    public BedrockEntityAgeableComponentWrapper() {}

    @HostAccess.Export
    public double duration() {
        throw new UnsupportedOperationException("Component property not implemented");
    }

    @HostAccess.Export
    public Object growUp() {
        throw new UnsupportedOperationException("EntityAgeableComponent.growUp not implemented");
    }

    @HostAccess.Export
    public String transformToItem() {
        throw new UnsupportedOperationException("EntityAgeableComponent.transformToItem not implemented");
    }

    @HostAccess.Export
    public Object getDropItems() {
        throw new UnsupportedOperationException("EntityAgeableComponent.getDropItems not implemented");
    }

    @HostAccess.Export
    public Object getFeedItems() {
        throw new UnsupportedOperationException("EntityAgeableComponent.getFeedItems not implemented");
    }
}
