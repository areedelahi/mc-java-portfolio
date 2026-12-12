package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemDurabilityComponentWrapper {

    public BedrockItemDurabilityComponentWrapper() {}

    @HostAccess.Export
    public double damage() {
        throw new UnsupportedOperationException("ItemDurabilityComponent.damage not implemented");
    }

    @HostAccess.Export
    public double maxDurability() {
        throw new UnsupportedOperationException("ItemDurabilityComponent.maxDurability not implemented");
    }

    @HostAccess.Export
    public boolean unbreakable() {
        throw new UnsupportedOperationException("ItemDurabilityComponent.unbreakable not implemented");
    }

    @HostAccess.Export
    public double getDamageChance(double unbreakingEnchantmentLevel) {
        throw new UnsupportedOperationException("ItemDurabilityComponent.getDamageChance not implemented");
    }

    @HostAccess.Export
    public Object getDamageChanceRange() {
        throw new UnsupportedOperationException("ItemDurabilityComponent.getDamageChanceRange not implemented");
    }
}
