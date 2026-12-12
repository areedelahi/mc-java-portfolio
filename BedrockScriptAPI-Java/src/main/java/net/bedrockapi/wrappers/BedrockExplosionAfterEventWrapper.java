package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockExplosionAfterEventWrapper {

    public BedrockExplosionAfterEventWrapper() {}

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("ExplosionAfterEvent.dimension not implemented");
    }

    @HostAccess.Export
    public Object getImpactedBlocks() {
        throw new UnsupportedOperationException("ExplosionAfterEvent.getImpactedBlocks not implemented");
    }
}
