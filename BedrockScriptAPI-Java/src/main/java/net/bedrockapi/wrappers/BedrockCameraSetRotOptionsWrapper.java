package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraSetRotOptionsWrapper {

    public BedrockCameraSetRotOptionsWrapper() {}

    @HostAccess.Export
    public Object rotation() {
        throw new UnsupportedOperationException("CameraSetRotOptions.rotation not implemented");
    }
}
