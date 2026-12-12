package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockRaycastHitWrapper {

    public BedrockBlockRaycastHitWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("BlockRaycastHit.block not implemented");
    }

    @HostAccess.Export
    public Object face() {
        throw new UnsupportedOperationException("BlockRaycastHit.face not implemented");
    }

    @HostAccess.Export
    public Object faceLocation() {
        throw new UnsupportedOperationException("BlockRaycastHit.faceLocation not implemented");
    }
}
