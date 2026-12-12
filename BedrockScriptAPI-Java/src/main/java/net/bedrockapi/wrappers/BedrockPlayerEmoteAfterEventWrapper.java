package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerEmoteAfterEventWrapper {

    public BedrockPlayerEmoteAfterEventWrapper() {}

    @HostAccess.Export
    public String personaPieceId() {
        throw new UnsupportedOperationException("PlayerEmoteAfterEvent.personaPieceId not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerEmoteAfterEvent.player not implemented");
    }
}
