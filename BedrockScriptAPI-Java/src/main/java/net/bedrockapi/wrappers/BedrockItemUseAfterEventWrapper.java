package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemUseAfterEventWrapper {

    public BedrockItemUseAfterEventWrapper() {}

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("ItemUseAfterEvent.itemStack not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemUseAfterEvent.source not implemented");
    }
}
