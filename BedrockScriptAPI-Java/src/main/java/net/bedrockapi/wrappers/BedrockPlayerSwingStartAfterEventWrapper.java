package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerSwingStartAfterEventWrapper {

    public BedrockPlayerSwingStartAfterEventWrapper() {}

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerSwingStartAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public Object swingSource() {
        throw new UnsupportedOperationException("PlayerSwingStartAfterEvent.swingSource not implemented");
    }
}
