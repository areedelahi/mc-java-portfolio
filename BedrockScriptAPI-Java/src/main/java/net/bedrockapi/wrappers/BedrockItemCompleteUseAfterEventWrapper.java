package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemCompleteUseAfterEventWrapper {

    public BedrockItemCompleteUseAfterEventWrapper() {}

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("ItemCompleteUseAfterEvent.itemStack not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemCompleteUseAfterEvent.source not implemented");
    }

    @HostAccess.Export
    public double useDuration() {
        throw new UnsupportedOperationException("ItemCompleteUseAfterEvent.useDuration not implemented");
    }
}
