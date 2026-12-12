package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectAddBeforeEventWrapper {

    public BedrockEffectAddBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("EffectAddBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public double duration() {
        throw new UnsupportedOperationException("EffectAddBeforeEvent.duration not implemented");
    }

    @HostAccess.Export
    public String effectType() {
        throw new UnsupportedOperationException("EffectAddBeforeEvent.effectType not implemented");
    }

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EffectAddBeforeEvent.entity not implemented");
    }
}
