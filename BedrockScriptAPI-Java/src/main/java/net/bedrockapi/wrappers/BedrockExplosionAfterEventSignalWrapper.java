package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockExplosionAfterEventSignalWrapper {

    public BedrockExplosionAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ExplosionAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ExplosionAfterEventSignal.unsubscribe not implemented");
    }
}
