package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerBreakBlockBeforeEventWrapper {

    public BedrockPlayerBreakBlockBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("PlayerBreakBlockBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerBreakBlockBeforeEvent.player not implemented");
    }
}
