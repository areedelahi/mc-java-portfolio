package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithBlockBeforeEventWrapper {

    public BedrockPlayerInteractWithBlockBeforeEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEvent.block not implemented");
    }

    @HostAccess.Export
    public Object blockFace() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEvent.blockFace not implemented");
    }

    @HostAccess.Export
    public boolean cancel() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEvent.cancel not implemented");
    }

    @HostAccess.Export
    public Object faceLocation() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEvent.faceLocation not implemented");
    }

    @HostAccess.Export
    public boolean isFirstEvent() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEvent.isFirstEvent not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockBeforeEvent.player not implemented");
    }
}
