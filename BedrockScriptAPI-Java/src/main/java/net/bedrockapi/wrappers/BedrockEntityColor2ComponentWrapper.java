package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityColor2ComponentWrapper {

    public BedrockEntityColor2ComponentWrapper() {}

    @HostAccess.Export
    public Object value() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
