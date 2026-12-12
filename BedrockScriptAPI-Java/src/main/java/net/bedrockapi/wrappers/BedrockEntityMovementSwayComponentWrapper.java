package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityMovementSwayComponentWrapper {

    public BedrockEntityMovementSwayComponentWrapper() {}

    @HostAccess.Export
    public double swayAmplitude() {
        throw new UnsupportedOperationException("EntityMovementSwayComponent.swayAmplitude not implemented");
    }

    @HostAccess.Export
    public double swayFrequency() {
        throw new UnsupportedOperationException("EntityMovementSwayComponent.swayFrequency not implemented");
    }
}
