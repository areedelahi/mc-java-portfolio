package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetItemCountFunctionWrapper {

    public BedrockSetItemCountFunctionWrapper() {}

    @HostAccess.Export
    public Object count() {
        throw new UnsupportedOperationException("SetItemCountFunction.count not implemented");
    }
}
