package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityAddRiderComponentWrapper {

    public BedrockEntityAddRiderComponentWrapper() {}

    @HostAccess.Export
    public String entityType() {
        throw new UnsupportedOperationException("EntityAddRiderComponent.entityType not implemented");
    }

    @HostAccess.Export
    public String spawnEvent() {
        throw new UnsupportedOperationException("EntityAddRiderComponent.spawnEvent not implemented");
    }
}
