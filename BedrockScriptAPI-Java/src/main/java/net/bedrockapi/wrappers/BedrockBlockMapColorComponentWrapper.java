package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockMapColorComponentWrapper {

    public BedrockBlockMapColorComponentWrapper() {}

    @HostAccess.Export
    public Object color() {
        throw new UnsupportedOperationException("BlockMapColorComponent.color not implemented");
    }

    @HostAccess.Export
    public Object tintedColor() {
        throw new UnsupportedOperationException("BlockMapColorComponent.tintedColor not implemented");
    }

    @HostAccess.Export
    public Object tintMethod() {
        throw new UnsupportedOperationException("BlockMapColorComponent.tintMethod not implemented");
    }
}
