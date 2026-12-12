package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import net.minecraft.server.level.ServerPlayer;

public class BedrockPlayerSpawnAfterEventWrapper {

    @HostAccess.Export
    public final Object player;
    
    @HostAccess.Export
    public final boolean initialSpawn;

    public BedrockPlayerSpawnAfterEventWrapper(ServerPlayer serverPlayer, boolean initialSpawn) {
        this.player = new BedrockPlayerWrapper(serverPlayer);
        this.initialSpawn = initialSpawn;
    }
}
