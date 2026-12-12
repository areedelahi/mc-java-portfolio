package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemStartUseAfterEventWrapper {

    public BedrockItemStartUseAfterEventWrapper() {}

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("ItemStartUseAfterEvent.itemStack not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemStartUseAfterEvent.source not implemented");
    }

    @HostAccess.Export
    public double useDuration() {
        throw new UnsupportedOperationException("ItemStartUseAfterEvent.useDuration not implemented");
    }
}
