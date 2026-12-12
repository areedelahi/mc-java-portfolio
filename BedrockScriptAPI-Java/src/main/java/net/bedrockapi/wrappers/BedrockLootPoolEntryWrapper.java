package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootPoolEntryWrapper {

    public BedrockLootPoolEntryWrapper() {}

    @HostAccess.Export
    public double quality() {
        throw new UnsupportedOperationException("LootPoolEntry.quality not implemented");
    }

    @HostAccess.Export
    public double weight() {
        throw new UnsupportedOperationException("LootPoolEntry.weight not implemented");
    }
}
