package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityBaseMovementComponentWrapper {

    public BedrockEntityBaseMovementComponentWrapper() {}

    @HostAccess.Export
    public double maxTurn() {
        throw new UnsupportedOperationException("EntityBaseMovementComponent.maxTurn not implemented");
    }
}
