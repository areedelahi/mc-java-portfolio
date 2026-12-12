package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectTypeWrapper {

    public BedrockEffectTypeWrapper() {}

    @HostAccess.Export
    public String getName() {
        throw new UnsupportedOperationException("EffectType.getName not implemented");
    }
}
