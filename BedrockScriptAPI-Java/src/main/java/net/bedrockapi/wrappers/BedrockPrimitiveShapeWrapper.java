package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPrimitiveShapeWrapper {

    public BedrockPrimitiveShapeWrapper() {}

    @HostAccess.Export
    public Object color() {
        throw new UnsupportedOperationException("PrimitiveShape.color not implemented");
    }

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("PrimitiveShape.dimension not implemented");
    }

    @HostAccess.Export
    public boolean hasDuration() {
        throw new UnsupportedOperationException("PrimitiveShape.hasDuration not implemented");
    }

    @HostAccess.Export
    public Object location() {
        throw new UnsupportedOperationException("PrimitiveShape.location not implemented");
    }

    @HostAccess.Export
    public Object rotation() {
        throw new UnsupportedOperationException("PrimitiveShape.rotation not implemented");
    }

    @HostAccess.Export
    public double scale() {
        throw new UnsupportedOperationException("PrimitiveShape.scale not implemented");
    }

    @HostAccess.Export
    public Object visibleTo() {
        throw new UnsupportedOperationException("PrimitiveShape.visibleTo not implemented");
    }

    @HostAccess.Export
    public void remove() {
        throw new UnsupportedOperationException("PrimitiveShape.remove not implemented");
    }

    @HostAccess.Export
    public void setLocation(Object location) {
        throw new UnsupportedOperationException("PrimitiveShape.setLocation not implemented");
    }
}
