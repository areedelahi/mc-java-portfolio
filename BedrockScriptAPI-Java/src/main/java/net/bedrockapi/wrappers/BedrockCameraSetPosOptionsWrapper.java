package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraSetPosOptionsWrapper {

    public BedrockCameraSetPosOptionsWrapper() {}

    @HostAccess.Export
    public Object facingLocation() {
        throw new UnsupportedOperationException("CameraSetPosOptions.facingLocation not implemented");
    }
}
