package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockExplosionBeforeEventSignalWrapper {

    public BedrockExplosionBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ExplosionBeforeEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ExplosionBeforeEventSignal.unsubscribe not implemented");
    }
}
