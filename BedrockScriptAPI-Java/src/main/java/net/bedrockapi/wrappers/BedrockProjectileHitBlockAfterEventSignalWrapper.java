package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockProjectileHitBlockAfterEventSignalWrapper {

    public BedrockProjectileHitBlockAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ProjectileHitBlockAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ProjectileHitBlockAfterEventSignal.unsubscribe not implemented");
    }
}
