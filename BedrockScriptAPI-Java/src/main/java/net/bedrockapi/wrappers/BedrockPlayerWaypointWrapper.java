package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerWaypointWrapper {

    public BedrockPlayerWaypointWrapper() {}

    @HostAccess.Export
    public Object playerRules() {
        throw new UnsupportedOperationException("PlayerWaypoint.playerRules not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerWaypoint.player not implemented");
    }

    @HostAccess.Export
    public Object textureSelector() {
        throw new UnsupportedOperationException("PlayerWaypoint.textureSelector not implemented");
    }
}
