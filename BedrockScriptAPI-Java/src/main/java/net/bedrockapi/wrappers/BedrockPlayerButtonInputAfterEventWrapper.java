package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerButtonInputAfterEventWrapper {

    public BedrockPlayerButtonInputAfterEventWrapper() {}

    @HostAccess.Export
    public Object button() {
        throw new UnsupportedOperationException("PlayerButtonInputAfterEvent.button not implemented");
    }

    @HostAccess.Export
    public Object newButtonState() {
        throw new UnsupportedOperationException("PlayerButtonInputAfterEvent.newButtonState not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerButtonInputAfterEvent.player not implemented");
    }
}
