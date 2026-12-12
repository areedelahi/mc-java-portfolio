package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockStructureManagerWrapper {

    public BedrockStructureManagerWrapper() {}

    @HostAccess.Export
    public Object createEmpty(String identifier, Object size, Object saveMode) {
        throw new UnsupportedOperationException("StructureManager.createEmpty not implemented");
    }

    @HostAccess.Export
    public Object identifier() {
        throw new UnsupportedOperationException("StructureManager.identifier not implemented");
    }

    @HostAccess.Export
    public Object dimension() {
        throw new UnsupportedOperationException("StructureManager.dimension not implemented");
    }

    @HostAccess.Export
    public Object from() {
        throw new UnsupportedOperationException("StructureManager.from not implemented");
    }

    @HostAccess.Export
    public Object to() {
        throw new UnsupportedOperationException("StructureManager.to not implemented");
    }

    @HostAccess.Export
    public boolean delete(String structure) {
        throw new UnsupportedOperationException("StructureManager.delete not implemented");
    }

    @HostAccess.Export
    public Object get(String identifier) {
        throw new UnsupportedOperationException("StructureManager.get not implemented");
    }

    @HostAccess.Export
    public Object getPackStructureIds() {
        throw new UnsupportedOperationException("StructureManager.getPackStructureIds not implemented");
    }

    @HostAccess.Export
    public Object getWorldStructureIds() {
        throw new UnsupportedOperationException("StructureManager.getWorldStructureIds not implemented");
    }

    @HostAccess.Export
    public String structure() {
        throw new UnsupportedOperationException("StructureManager.structure not implemented");
    }

    @HostAccess.Export
    public Object location() {
        throw new UnsupportedOperationException("StructureManager.location not implemented");
    }

    @HostAccess.Export
    public Object pool() {
        throw new UnsupportedOperationException("StructureManager.pool not implemented");
    }

    @HostAccess.Export
    public Object targetJigsaw() {
        throw new UnsupportedOperationException("StructureManager.targetJigsaw not implemented");
    }

    @HostAccess.Export
    public Object maxDepth() {
        throw new UnsupportedOperationException("StructureManager.maxDepth not implemented");
    }
}
