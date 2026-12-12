package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerHotbarSelectedSlotChangeAfterEventSignalWrapper {

    public BedrockPlayerHotbarSelectedSlotChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerHotbarSelectedSlotChangeAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerHotbarSelectedSlotChangeAfterEventSignal.unsubscribe not implemented");
    }
}
