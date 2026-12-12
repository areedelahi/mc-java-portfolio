package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityComponentWrapper {

    public BedrockEntityComponentWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("EntityComponent.entity not implemented");
    }
}
