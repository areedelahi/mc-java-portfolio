package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityVariantComponentWrapper {

    public BedrockEntityVariantComponentWrapper() {}

    @HostAccess.Export
    public double value() {
        throw new UnsupportedOperationException("Component property not implemented");
    }
}
