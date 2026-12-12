package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockAnimationOptionsWrapper {

    public BedrockAnimationOptionsWrapper() {}

    @HostAccess.Export
    public Object animation() {
        throw new UnsupportedOperationException("AnimationOptions.animation not implemented");
    }

    @HostAccess.Export
    public double totalTimeSeconds() {
        throw new UnsupportedOperationException("AnimationOptions.totalTimeSeconds not implemented");
    }
}
