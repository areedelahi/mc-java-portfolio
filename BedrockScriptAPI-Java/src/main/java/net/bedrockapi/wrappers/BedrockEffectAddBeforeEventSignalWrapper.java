package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEffectAddBeforeEventSignalWrapper {

    public BedrockEffectAddBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("EffectAddBeforeEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EffectAddBeforeEventSignal.unsubscribe not implemented");
    }
}
