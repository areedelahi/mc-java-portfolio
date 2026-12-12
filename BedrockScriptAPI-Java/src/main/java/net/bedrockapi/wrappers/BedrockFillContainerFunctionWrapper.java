package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockFillContainerFunctionWrapper {

    public BedrockFillContainerFunctionWrapper() {}

    @HostAccess.Export
    public String lootTable() {
        throw new UnsupportedOperationException("FillContainerFunction.lootTable not implemented");
    }
}
