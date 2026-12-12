package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootPoolWrapper {

    public BedrockLootPoolWrapper() {}

    @HostAccess.Export
    public Object bonusRolls() {
        throw new UnsupportedOperationException("LootPool.bonusRolls not implemented");
    }

    @HostAccess.Export
    public Object conditions() {
        throw new UnsupportedOperationException("LootPool.conditions not implemented");
    }

    @HostAccess.Export
    public Object entries() {
        throw new UnsupportedOperationException("LootPool.entries not implemented");
    }

    @HostAccess.Export
    public Object rolls() {
        throw new UnsupportedOperationException("LootPool.rolls not implemented");
    }
}
