package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootTableEntryWrapper {

    public BedrockLootTableEntryWrapper() {}

    @HostAccess.Export
    public Object lootTable() {
        throw new UnsupportedOperationException("LootTableEntry.lootTable not implemented");
    }
}
