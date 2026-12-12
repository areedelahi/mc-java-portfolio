package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectAddAfterEventWrapper {

    public BedrockEffectAddAfterEventWrapper() {}

    @HostAccess.Export
    public Object effect() {
        throw new UnsupportedOperationException("EffectAddAfterEvent.effect not implemented");
    }

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EffectAddAfterEvent.entity not implemented");
    }
}
