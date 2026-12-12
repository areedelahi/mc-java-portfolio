package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityLeashableComponentWrapper {

    public BedrockEntityLeashableComponentWrapper() {}

    @HostAccess.Export
    public boolean canBeStolen() {
        throw new UnsupportedOperationException("EntityLeashableComponent.canBeStolen not implemented");
    }

    @HostAccess.Export
    public double hardDistance() {
        throw new UnsupportedOperationException("EntityLeashableComponent.hardDistance not implemented");
    }

    @HostAccess.Export
    public boolean isLeashed() {
        throw new UnsupportedOperationException("EntityLeashableComponent.isLeashed not implemented");
    }

    @HostAccess.Export
    public double maxDistance() {
        throw new UnsupportedOperationException("EntityLeashableComponent.maxDistance not implemented");
    }

    @HostAccess.Export
    public double softDistance() {
        throw new UnsupportedOperationException("EntityLeashableComponent.softDistance not implemented");
    }

    @HostAccess.Export
    public void leashTo(Object leashHolder) {
        throw new UnsupportedOperationException("EntityLeashableComponent.leashTo not implemented");
    }

    @HostAccess.Export
    public void unleash() {
        throw new UnsupportedOperationException("EntityLeashableComponent.unleash not implemented");
    }
}
