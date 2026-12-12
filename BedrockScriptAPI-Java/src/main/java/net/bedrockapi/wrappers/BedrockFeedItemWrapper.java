package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockFeedItemWrapper {

    public BedrockFeedItemWrapper() {}

    @HostAccess.Export
    public double healAmount() {
        throw new UnsupportedOperationException("FeedItem.healAmount not implemented");
    }

    @HostAccess.Export
    public String item() {
        throw new UnsupportedOperationException("FeedItem.item not implemented");
    }

    @HostAccess.Export
    public Object getEffects() {
        throw new UnsupportedOperationException("FeedItem.getEffects not implemented");
    }
}
