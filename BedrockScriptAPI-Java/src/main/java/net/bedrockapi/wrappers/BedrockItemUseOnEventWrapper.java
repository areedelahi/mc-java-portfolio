package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemUseOnEventWrapper {

    public BedrockItemUseOnEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("ItemUseOnEvent.block not implemented");
    }

    @HostAccess.Export
    public Object blockFace() {
        throw new UnsupportedOperationException("ItemUseOnEvent.blockFace not implemented");
    }

    @HostAccess.Export
    public Object faceLocation() {
        throw new UnsupportedOperationException("ItemUseOnEvent.faceLocation not implemented");
    }

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("ItemUseOnEvent.itemStack not implemented");
    }
}
