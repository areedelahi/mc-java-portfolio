package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockStateTypeWrapper {

    public BedrockBlockStateTypeWrapper() {}

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("BlockStateType.id not implemented");
    }

    @HostAccess.Export
    public String validValues() {
        throw new UnsupportedOperationException("BlockStateType.validValues not implemented");
    }
}
