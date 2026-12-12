package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemInventoryComponentWrapper {

    public BedrockItemInventoryComponentWrapper() {}

    @HostAccess.Export
    public Object container() {
        throw new UnsupportedOperationException("ItemInventoryComponent.container not implemented");
    }
}
