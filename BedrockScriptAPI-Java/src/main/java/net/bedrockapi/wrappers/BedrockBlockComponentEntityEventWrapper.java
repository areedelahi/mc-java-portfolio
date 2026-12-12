package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentEntityEventWrapper {

    public BedrockBlockComponentEntityEventWrapper() {}

    @HostAccess.Export
    public Object blockPermutation() {
        throw new UnsupportedOperationException("BlockComponentEntityEvent.blockPermutation not implemented");
    }

    @HostAccess.Export
    public Object entitySource() {
        throw new UnsupportedOperationException("BlockComponentEntityEvent.entitySource not implemented");
    }

    @HostAccess.Export
    public String name() {
        throw new UnsupportedOperationException("BlockComponentEntityEvent.name not implemented");
    }
}
