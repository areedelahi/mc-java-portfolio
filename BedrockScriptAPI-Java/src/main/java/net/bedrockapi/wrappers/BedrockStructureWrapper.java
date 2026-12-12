package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockStructureWrapper {

    public BedrockStructureWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("Structure.id not implemented");
    }

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("Structure.isValid not implemented");
    }

    @HostAccess.Export
    public Object size() {
        throw new UnsupportedOperationException("Structure.size not implemented");
    }

    @HostAccess.Export
    public Object getBlockPermutation(Object location) {
        throw new UnsupportedOperationException("Structure.getBlockPermutation not implemented");
    }

    @HostAccess.Export
    public boolean getIsWaterlogged(Object location) {
        throw new UnsupportedOperationException("Structure.getIsWaterlogged not implemented");
    }

    @HostAccess.Export
    public Object saveAs(String identifier, Object saveMode) {
        throw new UnsupportedOperationException("Structure.saveAs not implemented");
    }

    @HostAccess.Export
    public void saveToWorld() {
        throw new UnsupportedOperationException("Structure.saveToWorld not implemented");
    }

    @HostAccess.Export
    public void setBlockPermutation(Object location, Object blockPermutation, boolean waterlogged) {
        throw new UnsupportedOperationException("Structure.setBlockPermutation not implemented");
    }
}
