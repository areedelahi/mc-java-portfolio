package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockFeedItemEffectWrapper {

    public BedrockFeedItemEffectWrapper() {}

    @HostAccess.Export
    public double amplifier() {
        throw new UnsupportedOperationException("FeedItemEffect.amplifier not implemented");
    }

    @HostAccess.Export
    public double chance() {
        throw new UnsupportedOperationException("FeedItemEffect.chance not implemented");
    }

    @HostAccess.Export
    public double duration() {
        throw new UnsupportedOperationException("FeedItemEffect.duration not implemented");
    }

    @HostAccess.Export
    public String name() {
        throw new UnsupportedOperationException("FeedItemEffect.name not implemented");
    }
}
