package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPotionEffectTypeWrapper {

    public BedrockPotionEffectTypeWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("PotionEffectType.id not implemented");
    }
}
