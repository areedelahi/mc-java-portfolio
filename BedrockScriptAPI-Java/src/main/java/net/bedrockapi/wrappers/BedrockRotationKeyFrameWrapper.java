package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRotationKeyFrameWrapper {

    public BedrockRotationKeyFrameWrapper() {}

    @HostAccess.Export
    public Object rotation() {
        throw new UnsupportedOperationException("RotationKeyFrame.rotation not implemented");
    }

    @HostAccess.Export
    public double timeSeconds() {
        throw new UnsupportedOperationException("RotationKeyFrame.timeSeconds not implemented");
    }
}
