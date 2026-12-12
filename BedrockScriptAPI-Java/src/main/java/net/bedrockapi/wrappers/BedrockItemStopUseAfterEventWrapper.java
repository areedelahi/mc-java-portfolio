package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemStopUseAfterEventWrapper {

    public BedrockItemStopUseAfterEventWrapper() {}

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemStopUseAfterEvent.source not implemented");
    }

    @HostAccess.Export
    public double useDuration() {
        throw new UnsupportedOperationException("ItemStopUseAfterEvent.useDuration not implemented");
    }
}
