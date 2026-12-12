package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRGBWrapper {

    public BedrockRGBWrapper() {}

    @HostAccess.Export
    public double blue() {
        throw new UnsupportedOperationException("RGB.blue not implemented");
    }

    @HostAccess.Export
    public double green() {
        throw new UnsupportedOperationException("RGB.green not implemented");
    }

    @HostAccess.Export
    public double red() {
        throw new UnsupportedOperationException("RGB.red not implemented");
    }
}
