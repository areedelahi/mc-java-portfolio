package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInventoryItemChangeAfterEventWrapper {

    public BedrockPlayerInventoryItemChangeAfterEventWrapper() {}

    @HostAccess.Export
    public Object inventoryType() {
        throw new UnsupportedOperationException("PlayerInventoryItemChangeAfterEvent.inventoryType not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInventoryItemChangeAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public double slot() {
        throw new UnsupportedOperationException("PlayerInventoryItemChangeAfterEvent.slot not implemented");
    }
}
