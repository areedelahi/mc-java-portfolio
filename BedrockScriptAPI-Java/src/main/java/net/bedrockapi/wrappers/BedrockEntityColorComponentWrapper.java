package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityColorComponentWrapper {

    public BedrockEntityColorComponentWrapper() {}

    @HostAccess.Export
    public double value() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
