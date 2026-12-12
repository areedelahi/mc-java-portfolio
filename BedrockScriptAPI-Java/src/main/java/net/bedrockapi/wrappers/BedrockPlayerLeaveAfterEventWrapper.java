package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import net.minecraft.server.level.ServerPlayer;

public class BedrockPlayerLeaveAfterEventWrapper {

    @HostAccess.Export
    public final String playerName;
    
    @HostAccess.Export
    public final String playerId;

    public BedrockPlayerLeaveAfterEventWrapper(ServerPlayer serverPlayer) {
        this.playerName = serverPlayer.getName().getString();
        this.playerId = serverPlayer.getUUID().toString();
    }
}
