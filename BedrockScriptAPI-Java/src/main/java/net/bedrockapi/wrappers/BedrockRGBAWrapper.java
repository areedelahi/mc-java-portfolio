package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRGBAWrapper {

    public BedrockRGBAWrapper() {}

    @HostAccess.Export
    public double alpha() {
        throw new UnsupportedOperationException("RGBA.alpha not implemented");
    }
}
