package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectTypesWrapper {

    public BedrockEffectTypesWrapper() {}

    @HostAccess.Export
    public Object get(String identifier) {
        throw new UnsupportedOperationException("EffectTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        throw new UnsupportedOperationException("EffectTypes.getAll not implemented");
    }
}
