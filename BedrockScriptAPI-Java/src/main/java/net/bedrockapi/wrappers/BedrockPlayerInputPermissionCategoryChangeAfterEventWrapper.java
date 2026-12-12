package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInputPermissionCategoryChangeAfterEventWrapper {

    public BedrockPlayerInputPermissionCategoryChangeAfterEventWrapper() {}

    @HostAccess.Export
    public Object category() {
        throw new UnsupportedOperationException("PlayerInputPermissionCategoryChangeAfterEvent.category not implemented");
    }

    @HostAccess.Export
    public boolean enabled() {
        throw new UnsupportedOperationException("PlayerInputPermissionCategoryChangeAfterEvent.enabled not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInputPermissionCategoryChangeAfterEvent.player not implemented");
    }
}
