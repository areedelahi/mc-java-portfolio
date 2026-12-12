package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLinearSplineWrapper {

    public BedrockLinearSplineWrapper() {}

    @HostAccess.Export
    public Object controlPoints() {
        throw new UnsupportedOperationException("LinearSpline.controlPoints not implemented");
    }
}
