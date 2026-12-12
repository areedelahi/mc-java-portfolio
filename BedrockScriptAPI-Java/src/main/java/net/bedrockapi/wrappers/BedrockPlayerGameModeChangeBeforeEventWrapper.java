package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerGameModeChangeBeforeEventWrapper {

    public BedrockPlayerGameModeChangeBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("PlayerGameModeChangeBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object fromGameMode() {
        throw new UnsupportedOperationException("PlayerGameModeChangeBeforeEvent.fromGameMode not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerGameModeChangeBeforeEvent.player not implemented");
    }

    @HostAccess.Export
    public Object toGameMode() {
        throw new UnsupportedOperationException("PlayerGameModeChangeBeforeEvent.toGameMode not implemented");
    }
}
