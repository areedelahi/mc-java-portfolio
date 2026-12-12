package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInventoryItemChangeAfterEventSignalWrapper {

    public BedrockPlayerInventoryItemChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerInventoryItemChangeAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerInventoryItemChangeAfterEventSignal.unsubscribe not implemented");
    }
}
