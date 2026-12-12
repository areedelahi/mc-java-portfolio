package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockCameraWrapper {

    public BedrockCameraWrapper() {}

    @HostAccess.Export
    public boolean isValid() {
        throw new UnsupportedOperationException("Camera.isValid not implemented");
    }

    @HostAccess.Export
    public void attachToEntity(Object attachCameraOptions) {
        throw new UnsupportedOperationException("Camera.attachToEntity not implemented");
    }

    @HostAccess.Export
    public void clear() {
        throw new UnsupportedOperationException("Camera.clear not implemented");
    }

    @HostAccess.Export
    public void fade(Object fadeCameraOptions) {
        throw new UnsupportedOperationException("Camera.fade not implemented");
    }

    @HostAccess.Export
    public void playAnimation(Object splineType, Object cameraAnimationOptions) {
        throw new UnsupportedOperationException("Camera.playAnimation not implemented");
    }

    @HostAccess.Export
    public Object cameraPreset() {
        throw new UnsupportedOperationException("Camera.cameraPreset not implemented");
    }

    @HostAccess.Export
    public void setDefaultCamera(String cameraPreset, Object easeOptions) {
        throw new UnsupportedOperationException("Camera.setDefaultCamera not implemented");
    }

    @HostAccess.Export
    public void setFov(Object fovCameraOptions) {
        throw new UnsupportedOperationException("Camera.setFov not implemented");
    }
}
