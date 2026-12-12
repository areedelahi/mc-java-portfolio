package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithEntityAfterEventWrapper {

    public BedrockPlayerInteractWithEntityAfterEventWrapper() {}

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public Object target() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityAfterEvent.target not implemented");
    }
}
