package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityOnFireComponentWrapper {

    public BedrockEntityOnFireComponentWrapper() {}

    @HostAccess.Export
    public double onFireTicksRemaining() {
        throw new UnsupportedOperationException("EntityOnFireComponent.onFireTicksRemaining not implemented");
    }
}
