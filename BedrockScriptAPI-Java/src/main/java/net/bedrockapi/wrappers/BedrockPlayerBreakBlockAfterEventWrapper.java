package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerBreakBlockAfterEventWrapper {

    public BedrockPlayerBreakBlockAfterEventWrapper() {}

    @HostAccess.Export
    public Object brokenBlockPermutation() {
        throw new UnsupportedOperationException("PlayerBreakBlockAfterEvent.brokenBlockPermutation not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerBreakBlockAfterEvent.player not implemented");
    }
}
