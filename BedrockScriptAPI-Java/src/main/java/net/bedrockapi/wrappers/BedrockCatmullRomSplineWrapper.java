package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCatmullRomSplineWrapper {

    public BedrockCatmullRomSplineWrapper() {}

    @HostAccess.Export
    public Object controlPoints() {
        throw new UnsupportedOperationException("CatmullRomSpline.controlPoints not implemented");
    }
}
