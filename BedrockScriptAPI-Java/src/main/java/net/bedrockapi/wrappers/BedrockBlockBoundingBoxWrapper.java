package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockBoundingBoxWrapper {

    public BedrockBlockBoundingBoxWrapper() {}

    @HostAccess.Export
    public Object max() {
        throw new UnsupportedOperationException("BlockBoundingBox.max not implemented");
    }

    @HostAccess.Export
    public Object min() {
        throw new UnsupportedOperationException("BlockBoundingBox.min not implemented");
    }
}
