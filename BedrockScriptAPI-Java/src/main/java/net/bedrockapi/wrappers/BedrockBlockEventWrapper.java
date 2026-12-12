package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockEventWrapper {

    public BedrockBlockEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("BlockEvent.block not implemented");
    }

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("BlockEvent.dimension not implemented");
    }
}
