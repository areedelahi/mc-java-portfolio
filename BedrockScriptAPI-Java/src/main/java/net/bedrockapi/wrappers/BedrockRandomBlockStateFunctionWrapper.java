package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRandomBlockStateFunctionWrapper {

    public BedrockRandomBlockStateFunctionWrapper() {}

    @HostAccess.Export
    public String blockState() {
        throw new UnsupportedOperationException("RandomBlockStateFunction.blockState not implemented");
    }

    @HostAccess.Export
    public Object values() {
        throw new UnsupportedOperationException("RandomBlockStateFunction.values not implemented");
    }
}
