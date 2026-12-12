package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityRaycastHitWrapper {

    public BedrockEntityRaycastHitWrapper() {}

    @HostAccess.Export
    public double distance() {
        throw new UnsupportedOperationException("EntityRaycastHit.distance not implemented");
    }

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityRaycastHit.entity not implemented");
    }
}
