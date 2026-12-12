package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerPlaceBlockAfterEventWrapper {

    public BedrockPlayerPlaceBlockAfterEventWrapper() {}

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerPlaceBlockAfterEvent.player not implemented");
    }
}
