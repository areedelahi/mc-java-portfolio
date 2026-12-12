package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityWaypointWrapper {

    public BedrockEntityWaypointWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityWaypoint.entity not implemented");
    }

    @HostAccess.Export
    public Object entityRules() {
        throw new UnsupportedOperationException("EntityWaypoint.entityRules not implemented");
    }

    @HostAccess.Export
    public Object textureSelector() {
        throw new UnsupportedOperationException("EntityWaypoint.textureSelector not implemented");
    }
}
