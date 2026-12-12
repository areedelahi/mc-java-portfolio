package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityStrengthComponentWrapper {

    public BedrockEntityStrengthComponentWrapper() {}

    @HostAccess.Export
    public double max() {
        throw new UnsupportedOperationException("Component property not implemented");
    }

    @HostAccess.Export
    public double value() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
