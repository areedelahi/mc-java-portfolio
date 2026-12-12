package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraTargetOptionsWrapper {

    public BedrockCameraTargetOptionsWrapper() {}

    @HostAccess.Export
    public Object targetEntity() {
        throw new UnsupportedOperationException("CameraTargetOptions.targetEntity not implemented");
    }
}
