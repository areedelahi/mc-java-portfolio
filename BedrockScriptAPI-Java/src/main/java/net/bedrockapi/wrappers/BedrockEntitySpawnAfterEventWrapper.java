package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntitySpawnAfterEventWrapper {

    public BedrockEntitySpawnAfterEventWrapper() {}

    @HostAccess.Export
    public Object cause() {
        throw new UnsupportedOperationException("EntitySpawnAfterEvent.cause not implemented");
    }

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntitySpawnAfterEvent.entity not implemented");
    }
}
