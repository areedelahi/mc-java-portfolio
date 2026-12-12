package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTickingAreaManagerWrapper {

    public BedrockTickingAreaManagerWrapper() {}

    @HostAccess.Export
    public double chunkCount() {
        throw new UnsupportedOperationException("TickingAreaManager.chunkCount not implemented");
    }

    @HostAccess.Export
    public double maxChunkCount() {
        throw new UnsupportedOperationException("TickingAreaManager.maxChunkCount not implemented");
    }

    @HostAccess.Export
    public Object createTickingArea(String identifier, Object options) {
        throw new UnsupportedOperationException("TickingAreaManager.createTickingArea not implemented");
    }

    @HostAccess.Export
    public Object getAllTickingAreas() {
        throw new UnsupportedOperationException("TickingAreaManager.getAllTickingAreas not implemented");
    }

    @HostAccess.Export
    public Object getTickingArea(String identifier) {
        throw new UnsupportedOperationException("TickingAreaManager.getTickingArea not implemented");
    }

    @HostAccess.Export
    public boolean hasCapacity(Object options) {
        throw new UnsupportedOperationException("TickingAreaManager.hasCapacity not implemented");
    }

    @HostAccess.Export
    public boolean hasTickingArea(String identifier) {
        throw new UnsupportedOperationException("TickingAreaManager.hasTickingArea not implemented");
    }

    @HostAccess.Export
    public void removeAllTickingAreas() {
        throw new UnsupportedOperationException("TickingAreaManager.removeAllTickingAreas not implemented");
    }

    @HostAccess.Export
    public void removeTickingArea(String identifier) {
        throw new UnsupportedOperationException("TickingAreaManager.removeTickingArea not implemented");
    }
}
