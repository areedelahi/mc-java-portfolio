package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityFlyingSpeedComponentWrapper {

    public BedrockEntityFlyingSpeedComponentWrapper() {}

    @HostAccess.Export
    public double value() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
