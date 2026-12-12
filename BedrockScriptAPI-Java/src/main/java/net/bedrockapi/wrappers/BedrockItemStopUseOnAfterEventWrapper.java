package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemStopUseOnAfterEventWrapper {

    public BedrockItemStopUseOnAfterEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("ItemStopUseOnAfterEvent.block not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemStopUseOnAfterEvent.source not implemented");
    }
}
