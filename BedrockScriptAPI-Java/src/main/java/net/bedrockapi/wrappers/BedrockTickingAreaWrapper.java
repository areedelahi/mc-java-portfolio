package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTickingAreaWrapper {

    public BedrockTickingAreaWrapper() {}

    @HostAccess.Export
    public Object boundingBox() {
        throw new UnsupportedOperationException("TickingArea.boundingBox not implemented");
    }

    @HostAccess.Export
    public double chunkCount() {
        throw new UnsupportedOperationException("TickingArea.chunkCount not implemented");
    }

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("TickingArea.dimension not implemented");
    }

    @HostAccess.Export
    public String identifier() {
        throw new UnsupportedOperationException("TickingArea.identifier not implemented");
    }

    @HostAccess.Export
    public boolean isFullyLoaded() {
        throw new UnsupportedOperationException("TickingArea.isFullyLoaded not implemented");
    }
}
