package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockVolumeWrapper {

    public BedrockBlockVolumeWrapper() {}

    @HostAccess.Export
    public Object to() {
        throw new UnsupportedOperationException("BlockVolume.to not implemented");
    }

    @HostAccess.Export
    public boolean doesLocationTouchFaces(Object pos) {
        throw new UnsupportedOperationException("BlockVolume.doesLocationTouchFaces not implemented");
    }

    @HostAccess.Export
    public boolean doesVolumeTouchFaces(Object other) {
        throw new UnsupportedOperationException("BlockVolume.doesVolumeTouchFaces not implemented");
    }

    @HostAccess.Export
    public Object intersects(Object other) {
        throw new UnsupportedOperationException("BlockVolume.intersects not implemented");
    }
}
