package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentEntityFallOnEventWrapper {

    public BedrockBlockComponentEntityFallOnEventWrapper() {}

    @HostAccess.Export
    public double fallDistance() {
        throw new UnsupportedOperationException("BlockComponentEntityFallOnEvent.fallDistance not implemented");
    }
}
