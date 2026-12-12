package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityPushThroughComponentWrapper {

    public BedrockEntityPushThroughComponentWrapper() {}

    @HostAccess.Export
    public double value() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
