package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockClientSystemInfoWrapper {

    public BedrockClientSystemInfoWrapper() {}

    @HostAccess.Export
    public String locale() {
        throw new UnsupportedOperationException("ClientSystemInfo.locale not implemented");
    }

    @HostAccess.Export
    public double maxRenderDistance() {
        throw new UnsupportedOperationException("ClientSystemInfo.maxRenderDistance not implemented");
    }

    @HostAccess.Export
    public Object platformType() {
        throw new UnsupportedOperationException("ClientSystemInfo.platformType not implemented");
    }
}
