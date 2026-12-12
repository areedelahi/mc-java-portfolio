package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSetItemDataFunctionWrapper {

    public BedrockSetItemDataFunctionWrapper() {}

    @HostAccess.Export
    public Object data() {
        throw new UnsupportedOperationException("SetItemDataFunction.data not implemented");
    }
}
