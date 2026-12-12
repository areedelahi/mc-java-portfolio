package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityDefinitionFeedItemWrapper {

    public BedrockEntityDefinitionFeedItemWrapper() {}

    @HostAccess.Export
    public double growth() {
        throw new UnsupportedOperationException("EntityDefinitionFeedItem.growth not implemented");
    }

    @HostAccess.Export
    public String item() {
        throw new UnsupportedOperationException("EntityDefinitionFeedItem.item not implemented");
    }
}
