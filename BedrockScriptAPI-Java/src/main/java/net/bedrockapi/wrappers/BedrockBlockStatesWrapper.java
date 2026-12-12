package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockStatesWrapper {

    public BedrockBlockStatesWrapper() {}

    @HostAccess.Export
    public Object get(String stateName) {
        throw new UnsupportedOperationException("BlockStates.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        throw new UnsupportedOperationException("BlockStates.getAll not implemented");
    }
}
