package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPotionDeliveryTypeWrapper {

    public BedrockPotionDeliveryTypeWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("PotionDeliveryType.id not implemented");
    }
}
