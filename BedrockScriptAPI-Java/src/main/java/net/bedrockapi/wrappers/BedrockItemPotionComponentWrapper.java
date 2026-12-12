package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemPotionComponentWrapper {

    public BedrockItemPotionComponentWrapper() {}

    @HostAccess.Export
    public Object potionDeliveryType() {
        throw new UnsupportedOperationException("ItemPotionComponent.potionDeliveryType not implemented");
    }

    @HostAccess.Export
    public Object potionEffectType() {
        throw new UnsupportedOperationException("ItemPotionComponent.potionEffectType not implemented");
    }
}
