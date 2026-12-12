package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntitySpawnAfterEventSignalWrapper {

    public BedrockEntitySpawnAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("EntitySpawnAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntitySpawnAfterEventSignal.unsubscribe not implemented");
    }
}
