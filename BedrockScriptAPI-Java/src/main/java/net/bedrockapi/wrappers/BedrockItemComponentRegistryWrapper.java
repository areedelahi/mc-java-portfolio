package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemComponentRegistryWrapper {

    public BedrockItemComponentRegistryWrapper() {}

    @HostAccess.Export
    public void registerCustomComponent(String name, Object itemCustomComponent) {
        throw new UnsupportedOperationException("ItemComponentRegistry.registerCustomComponent not implemented");
    }
}
