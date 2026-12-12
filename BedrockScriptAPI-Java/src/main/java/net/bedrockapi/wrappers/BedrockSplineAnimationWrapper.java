package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSplineAnimationWrapper {

    public BedrockSplineAnimationWrapper() {}

    @HostAccess.Export
    public Object progressKeyFrames() {
        throw new UnsupportedOperationException("SplineAnimation.progressKeyFrames not implemented");
    }

    @HostAccess.Export
    public Object rotationKeyFrames() {
        throw new UnsupportedOperationException("SplineAnimation.rotationKeyFrames not implemented");
    }
}
