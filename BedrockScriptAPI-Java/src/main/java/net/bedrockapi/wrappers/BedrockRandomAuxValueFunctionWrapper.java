package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRandomAuxValueFunctionWrapper {

    public BedrockRandomAuxValueFunctionWrapper() {}

    @HostAccess.Export
    public Object values() {
        throw new UnsupportedOperationException("RandomAuxValueFunction.values not implemented");
    }
}
