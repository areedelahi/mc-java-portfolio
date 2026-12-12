package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerLeaveBeforeEventWrapper {

    public BedrockPlayerLeaveBeforeEventWrapper() {}

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerLeaveBeforeEvent.player not implemented");
    }
}
