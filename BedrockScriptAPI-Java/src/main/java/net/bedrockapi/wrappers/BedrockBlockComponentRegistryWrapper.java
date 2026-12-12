package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockComponentRegistryWrapper {

    public BedrockBlockComponentRegistryWrapper() {}

    @HostAccess.Export
    public void registerCustomComponent(String name, Object customComponent) {
        throw new UnsupportedOperationException("BlockComponentRegistry.registerCustomComponent not implemented");
    }
}
