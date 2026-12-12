package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentBeforeDurabilityDamageEventWrapper {

    public BedrockItemComponentBeforeDurabilityDamageEventWrapper() {}

    @HostAccess.Export
    public Object attackingEntity() {
        throw new UnsupportedOperationException("ItemComponentBeforeDurabilityDamageEvent.attackingEntity not implemented");
    }

    @HostAccess.Export
    public double durabilityDamage() {
        throw new UnsupportedOperationException("ItemComponentBeforeDurabilityDamageEvent.durabilityDamage not implemented");
    }

    @HostAccess.Export
    public Object hitEntity() {
        throw new UnsupportedOperationException("ItemComponentBeforeDurabilityDamageEvent.hitEntity not implemented");
    }
}
