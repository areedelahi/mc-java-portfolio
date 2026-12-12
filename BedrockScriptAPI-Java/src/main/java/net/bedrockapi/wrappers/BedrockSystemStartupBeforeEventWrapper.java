package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;
import net.minecraft.server.MinecraftServer;

public class BedrockSystemStartupBeforeEventWrapper {

    @HostAccess.Export
    public final BedrockCustomCommandRegistryWrapper customCommandRegistry;

    public BedrockSystemStartupBeforeEventWrapper(MinecraftServer server) {
        this.customCommandRegistry = new BedrockCustomCommandRegistryWrapper(server);
    }
}
