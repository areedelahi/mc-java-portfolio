package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectAddAfterEventSignalWrapper {

    public BedrockEffectAddAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EffectAddAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EffectAddAfterEventSignal.unsubscribe not implemented");
    }
}
