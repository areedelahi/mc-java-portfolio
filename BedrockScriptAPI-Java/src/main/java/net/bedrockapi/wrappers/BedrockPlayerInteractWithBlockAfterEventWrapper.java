package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerInteractWithBlockAfterEventWrapper {

    public BedrockPlayerInteractWithBlockAfterEventWrapper() {}

    @HostAccess.Export
    public Object block() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEvent.block not implemented");
    }

    @HostAccess.Export
    public Object blockFace() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEvent.blockFace not implemented");
    }

    @HostAccess.Export
    public Object faceLocation() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEvent.faceLocation not implemented");
    }

    @HostAccess.Export
    public boolean isFirstEvent() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEvent.isFirstEvent not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerInteractWithBlockAfterEvent.player not implemented");
    }
}
