package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithEntityBeforeEventWrapper {

    public BedrockPlayerInteractWithEntityBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityBeforeEvent.player not implemented");
    }

    @HostAccess.Export
    public Object target() {
        throw new UnsupportedOperationException("PlayerInteractWithEntityBeforeEvent.target not implemented");
    }
}
