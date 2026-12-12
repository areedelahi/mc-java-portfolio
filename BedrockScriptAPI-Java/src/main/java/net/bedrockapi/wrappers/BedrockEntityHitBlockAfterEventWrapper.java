package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHitBlockAfterEventWrapper {

    public BedrockEntityHitBlockAfterEventWrapper() {}

    @HostAccess.Export
    public Object blockFace() {
        throw new UnsupportedOperationException("EntityHitBlockAfterEvent.blockFace not implemented");
    }

    @HostAccess.Export
    public Object damagingEntity() {
        throw new UnsupportedOperationException("EntityHitBlockAfterEvent.damagingEntity not implemented");
    }

    @HostAccess.Export
    public Object hitBlock() {
        throw new UnsupportedOperationException("EntityHitBlockAfterEvent.hitBlock not implemented");
    }

    @HostAccess.Export
    public Object hitBlockPermutation() {
        throw new UnsupportedOperationException("EntityHitBlockAfterEvent.hitBlockPermutation not implemented");
    }
}
