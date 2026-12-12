package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerHotbarSelectedSlotChangeAfterEventWrapper {

    public BedrockPlayerHotbarSelectedSlotChangeAfterEventWrapper() {}

    @HostAccess.Export
    public double newSlotSelected() {
        throw new UnsupportedOperationException("PlayerHotbarSelectedSlotChangeAfterEvent.newSlotSelected not implemented");
    }

    @HostAccess.Export
    public Object player() {
        throw new UnsupportedOperationException("PlayerHotbarSelectedSlotChangeAfterEvent.player not implemented");
    }

    @HostAccess.Export
    public double previousSlotSelected() {
        throw new UnsupportedOperationException("PlayerHotbarSelectedSlotChangeAfterEvent.previousSlotSelected not implemented");
    }
}
