package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockAABBWrapper {

    public BedrockAABBWrapper() {}

    @HostAccess.Export
    public Object center() {
        throw new UnsupportedOperationException("AABB.center not implemented");
    }

    @HostAccess.Export
    public Object extent() {
        throw new UnsupportedOperationException("AABB.extent not implemented");
    }
}
