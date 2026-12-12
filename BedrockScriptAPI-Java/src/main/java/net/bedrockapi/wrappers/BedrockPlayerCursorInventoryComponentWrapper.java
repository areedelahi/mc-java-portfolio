package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerCursorInventoryComponentWrapper {

    public BedrockPlayerCursorInventoryComponentWrapper() {}

    @HostAccess.Export
    public void clear() {
        throw new UnsupportedOperationException("PlayerCursorInventoryComponent.clear not implemented");
    }
}
