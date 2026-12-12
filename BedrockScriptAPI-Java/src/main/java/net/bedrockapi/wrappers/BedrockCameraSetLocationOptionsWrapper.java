package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraSetLocationOptionsWrapper {

    public BedrockCameraSetLocationOptionsWrapper() {}

    @HostAccess.Export
    public Object location() {
        throw new UnsupportedOperationException("CameraSetLocationOptions.location not implemented");
    }
}
