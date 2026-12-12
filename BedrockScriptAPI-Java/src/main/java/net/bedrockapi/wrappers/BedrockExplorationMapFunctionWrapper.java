package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockExplorationMapFunctionWrapper {

    public BedrockExplorationMapFunctionWrapper() {}

    @HostAccess.Export
    public String destination() {
        throw new UnsupportedOperationException("ExplorationMapFunction.destination not implemented");
    }
}
