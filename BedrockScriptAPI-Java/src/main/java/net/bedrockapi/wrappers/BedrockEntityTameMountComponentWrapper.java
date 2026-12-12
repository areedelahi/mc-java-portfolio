package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityTameMountComponentWrapper {

    public BedrockEntityTameMountComponentWrapper() {}

    @HostAccess.Export
    public boolean isTamed() {
        throw new UnsupportedOperationException("EntityTameMountComponent.isTamed not implemented");
    }

    @HostAccess.Export
    public boolean isTamedToPlayer() {
        throw new UnsupportedOperationException("EntityTameMountComponent.isTamedToPlayer not implemented");
    }

    @HostAccess.Export
    public void tame(boolean showParticles) {
        throw new UnsupportedOperationException("EntityTameMountComponent.tame not implemented");
    }

    @HostAccess.Export
    public boolean tameToPlayer(boolean showParticles, Object player) {
        throw new UnsupportedOperationException("EntityTameMountComponent.tameToPlayer not implemented");
    }
}
