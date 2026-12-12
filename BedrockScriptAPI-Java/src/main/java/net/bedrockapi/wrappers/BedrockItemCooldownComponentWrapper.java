package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemCooldownComponentWrapper {

    public BedrockItemCooldownComponentWrapper() {}

    @HostAccess.Export
    public String cooldownCategory() {
        throw new UnsupportedOperationException("ItemCooldownComponent.cooldownCategory not implemented");
    }

    @HostAccess.Export
    public double cooldownTicks() {
        throw new UnsupportedOperationException("ItemCooldownComponent.cooldownTicks not implemented");
    }

    @HostAccess.Export
    public double getCooldownTicksRemaining(Object player) {
        throw new UnsupportedOperationException("ItemCooldownComponent.getCooldownTicksRemaining not implemented");
    }

    @HostAccess.Export
    public boolean isCooldownCategory(String cooldownCategory) {
        throw new UnsupportedOperationException("ItemCooldownComponent.isCooldownCategory not implemented");
    }

    @HostAccess.Export
    public void startCooldown(Object player) {
        throw new UnsupportedOperationException("ItemCooldownComponent.startCooldown not implemented");
    }
}
