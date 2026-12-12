package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootPoolTiersWrapper {

    public BedrockLootPoolTiersWrapper() {}

    @HostAccess.Export
    public double bonusChance() {
        throw new UnsupportedOperationException("LootPoolTiers.bonusChance not implemented");
    }

    @HostAccess.Export
    public double bonusRolls() {
        throw new UnsupportedOperationException("LootPoolTiers.bonusRolls not implemented");
    }

    @HostAccess.Export
    public double initialRange() {
        throw new UnsupportedOperationException("LootPoolTiers.initialRange not implemented");
    }
}
