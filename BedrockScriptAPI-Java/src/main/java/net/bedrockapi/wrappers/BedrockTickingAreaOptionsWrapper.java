package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTickingAreaOptionsWrapper {

    public BedrockTickingAreaOptionsWrapper() {}

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("TickingAreaOptions.dimension not implemented");
    }

    @HostAccess.Export
    public Object from() {
        throw new UnsupportedOperationException("TickingAreaOptions.from not implemented");
    }

    @HostAccess.Export
    public Object to() {
        throw new UnsupportedOperationException("TickingAreaOptions.to not implemented");
    }
}
