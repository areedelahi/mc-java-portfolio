package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCustomTextureWrapper {

    public BedrockCustomTextureWrapper() {}

    @HostAccess.Export
    public double iconHeight() {
        throw new UnsupportedOperationException("CustomTexture.iconHeight not implemented");
    }

    @HostAccess.Export
    public double iconWidth() {
        throw new UnsupportedOperationException("CustomTexture.iconWidth not implemented");
    }

    @HostAccess.Export
    public String path() {
        throw new UnsupportedOperationException("CustomTexture.path not implemented");
    }
}
