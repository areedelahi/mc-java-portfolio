package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityMovementGlideComponentWrapper {

    public BedrockEntityMovementGlideComponentWrapper() {}

    @HostAccess.Export
    public double speedWhenTurning() {
        throw new UnsupportedOperationException("EntityMovementGlideComponent.speedWhenTurning not implemented");
    }

    @HostAccess.Export
    public double startSpeed() {
        throw new UnsupportedOperationException("EntityMovementGlideComponent.startSpeed not implemented");
    }
}
