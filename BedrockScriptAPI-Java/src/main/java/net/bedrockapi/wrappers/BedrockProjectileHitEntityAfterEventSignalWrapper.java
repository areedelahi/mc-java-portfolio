package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockProjectileHitEntityAfterEventSignalWrapper {

    public BedrockProjectileHitEntityAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ProjectileHitEntityAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ProjectileHitEntityAfterEventSignal.unsubscribe not implemented");
    }
}
