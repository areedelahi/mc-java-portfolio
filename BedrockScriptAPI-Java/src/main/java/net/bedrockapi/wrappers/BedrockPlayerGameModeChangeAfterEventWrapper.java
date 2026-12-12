package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerGameModeChangeAfterEventWrapper {

    public BedrockPlayerGameModeChangeAfterEventWrapper() {}

    @HostAccess.Export
    public Object fromGameMode() {
        throw new UnsupportedOperationException("PlayerGameModeChangeAfterEvent.fromGameMode not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerGameModeChangeAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public Object toGameMode() {
        throw new UnsupportedOperationException("PlayerGameModeChangeAfterEvent.toGameMode not implemented");
    }
}
