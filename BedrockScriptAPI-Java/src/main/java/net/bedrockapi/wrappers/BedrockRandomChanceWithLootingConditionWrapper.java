package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRandomChanceWithLootingConditionWrapper {

    public BedrockRandomChanceWithLootingConditionWrapper() {}

    @HostAccess.Export
    public double chance() {
        throw new UnsupportedOperationException("RandomChanceWithLootingCondition.chance not implemented");
    }

    @HostAccess.Export
    public double lootingMultiplier() {
        throw new UnsupportedOperationException("RandomChanceWithLootingCondition.lootingMultiplier not implemented");
    }
}
