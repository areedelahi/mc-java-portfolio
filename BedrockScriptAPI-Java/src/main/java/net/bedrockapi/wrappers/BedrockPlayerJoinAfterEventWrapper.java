package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerJoinAfterEventWrapper {

    public BedrockPlayerJoinAfterEventWrapper() {}

    @HostAccess.Export
    public String playerId() {
        throw new UnsupportedOperationException("PlayerJoinAfterEvent.playerId not implemented");
    }

    @HostAccess.Export
    public String playerName() {
        throw new UnsupportedOperationException("PlayerJoinAfterEvent.playerName not implemented");
    }
}
