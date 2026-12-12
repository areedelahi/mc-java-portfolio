package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetItemNameFunctionWrapper {

    public BedrockSetItemNameFunctionWrapper() {}

    @HostAccess.Export
    public String name() {
        throw new UnsupportedOperationException("SetItemNameFunction.name not implemented");
    }
}
