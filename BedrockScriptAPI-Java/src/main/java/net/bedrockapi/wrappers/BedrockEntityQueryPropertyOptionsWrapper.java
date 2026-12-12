package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityQueryPropertyOptionsWrapper {

    public BedrockEntityQueryPropertyOptionsWrapper() {}

    @HostAccess.Export
    public String propertyId() {
        throw new UnsupportedOperationException("EntityQueryPropertyOptions.propertyId not implemented");
    }
}
