package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentWrapper {

    public BedrockBlockComponentWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("BlockComponent.block not implemented");
    }
}
