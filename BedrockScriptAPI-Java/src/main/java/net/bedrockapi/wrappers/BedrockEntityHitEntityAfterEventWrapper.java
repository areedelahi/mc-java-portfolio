package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHitEntityAfterEventWrapper {

    public BedrockEntityHitEntityAfterEventWrapper() {}

    @HostAccess.Export
    public Object damagingEntity() {
        throw new UnsupportedOperationException("EntityHitEntityAfterEvent.damagingEntity not implemented");
    }

    @HostAccess.Export
    public Object hitEntity() {
        throw new UnsupportedOperationException("EntityHitEntityAfterEvent.hitEntity not implemented");
    }
}
