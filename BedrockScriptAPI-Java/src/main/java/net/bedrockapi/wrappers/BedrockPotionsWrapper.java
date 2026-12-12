package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPotionsWrapper {

    public BedrockPotionsWrapper() {}

    @HostAccess.Export
    public Object getAllDeliveryTypes() {
        throw new UnsupportedOperationException("Potions.getAllDeliveryTypes not implemented");
    }

    @HostAccess.Export
    public Object getAllEffectTypes() {
        throw new UnsupportedOperationException("Potions.getAllEffectTypes not implemented");
    }

    @HostAccess.Export
    public Object getDeliveryType(String potionDeliveryId) {
        throw new UnsupportedOperationException("Potions.getDeliveryType not implemented");
    }

    @HostAccess.Export
    public Object getEffectType(String potionEffectId) {
        throw new UnsupportedOperationException("Potions.getEffectType not implemented");
    }

    @HostAccess.Export
    public String potionEffectType() {
        throw new UnsupportedOperationException("Potions.potionEffectType not implemented");
    }

    @HostAccess.Export
    public String potionDeliveryType() {
        throw new UnsupportedOperationException("Potions.potionDeliveryType not implemented");
    }
}
