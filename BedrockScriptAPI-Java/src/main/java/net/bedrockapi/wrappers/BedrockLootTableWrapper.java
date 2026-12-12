package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootTableWrapper {

    public BedrockLootTableWrapper() {}

    @HostAccess.Export
    public String path() {
        throw new UnsupportedOperationException("LootTable.path not implemented");
    }

    @HostAccess.Export
    public Object pools() {
        throw new UnsupportedOperationException("LootTable.pools not implemented");
    }
}
