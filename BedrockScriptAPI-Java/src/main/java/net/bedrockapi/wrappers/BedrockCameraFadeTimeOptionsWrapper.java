package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraFadeTimeOptionsWrapper {

    public BedrockCameraFadeTimeOptionsWrapper() {}

    @HostAccess.Export
    public double fadeInTime() {
        throw new UnsupportedOperationException("CameraFadeTimeOptions.fadeInTime not implemented");
    }

    @HostAccess.Export
    public double fadeOutTime() {
        throw new UnsupportedOperationException("CameraFadeTimeOptions.fadeOutTime not implemented");
    }

    @HostAccess.Export
    public double holdTime() {
        throw new UnsupportedOperationException("CameraFadeTimeOptions.holdTime not implemented");
    }
}
