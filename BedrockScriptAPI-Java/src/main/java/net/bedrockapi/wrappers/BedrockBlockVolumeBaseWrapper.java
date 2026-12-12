package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockVolumeBaseWrapper {

    public BedrockBlockVolumeBaseWrapper() {}

    @HostAccess.Export
    public Object getBlockLocationIterator() {
        throw new UnsupportedOperationException("BlockVolumeBase.getBlockLocationIterator not implemented");
    }

    @HostAccess.Export
    public double getCapacity() {
        throw new UnsupportedOperationException("BlockVolumeBase.getCapacity not implemented");
    }

    @HostAccess.Export
    public Object getMax() {
        throw new UnsupportedOperationException("BlockVolumeBase.getMax not implemented");
    }

    @HostAccess.Export
    public Object getMin() {
        throw new UnsupportedOperationException("BlockVolumeBase.getMin not implemented");
    }

    @HostAccess.Export
    public Object getSpan() {
        throw new UnsupportedOperationException("BlockVolumeBase.getSpan not implemented");
    }

    @HostAccess.Export
    public boolean isInside(Object location) {
        throw new UnsupportedOperationException("BlockVolumeBase.isInside not implemented");
    }

    @HostAccess.Export
    public void translate(Object delta) {
        throw new UnsupportedOperationException("BlockVolumeBase.translate not implemented");
    }
}
