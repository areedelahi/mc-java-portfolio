package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockBlockHitInformationWrapper {

    public BedrockBlockHitInformationWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("BlockHitInformation.block not implemented");
    }

    @HostAccess.Export
    public Object face() {
        throw new UnsupportedOperationException("BlockHitInformation.face not implemented");
    }

    @HostAccess.Export
    public Object faceLocation() {
        throw new UnsupportedOperationException("BlockHitInformation.faceLocation not implemented");
    }
}
