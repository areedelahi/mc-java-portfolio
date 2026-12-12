package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockProgressKeyFrameWrapper {

    public BedrockProgressKeyFrameWrapper() {}

    @HostAccess.Export
    public double alpha() {
        throw new UnsupportedOperationException("ProgressKeyFrame.alpha not implemented");
    }

    @HostAccess.Export
    public double timeSeconds() {
        throw new UnsupportedOperationException("ProgressKeyFrame.timeSeconds not implemented");
    }
}
