package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraAttachOptionsWrapper {

    public BedrockCameraAttachOptionsWrapper() {}

    @HostAccess.Export
    public Object entity() {
        throw new UnsupportedOperationException("CameraAttachOptions.entity not implemented");
    }

    @HostAccess.Export
    public Object locator() {
        throw new UnsupportedOperationException("CameraAttachOptions.locator not implemented");
    }
}
