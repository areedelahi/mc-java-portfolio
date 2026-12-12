package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraSetFacingOptionsWrapper {

    public BedrockCameraSetFacingOptionsWrapper() {}

    @HostAccess.Export
    public Object facingEntity() {
        throw new UnsupportedOperationException("CameraSetFacingOptions.facingEntity not implemented");
    }
}
