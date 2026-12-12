package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemStartUseOnAfterEventWrapper {

    public BedrockItemStartUseOnAfterEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("ItemStartUseOnAfterEvent.block not implemented");
    }

    @HostAccess.Export
    public Object blockFace() {
        throw new UnsupportedOperationException("ItemStartUseOnAfterEvent.blockFace not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemStartUseOnAfterEvent.source not implemented");
    }
}
