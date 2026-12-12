package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockExplosionBeforeEventWrapper {

    public BedrockExplosionBeforeEventWrapper() {}

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("ExplosionBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public void setImpactedBlocks(Object blocks) {
        throw new UnsupportedOperationException("ExplosionBeforeEvent.setImpactedBlocks not implemented");
    }
}
