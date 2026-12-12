package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemCompleteUseEventWrapper {

    public BedrockItemCompleteUseEventWrapper() {}

    @HostAccess.Export
    public Object itemStack() {
        throw new UnsupportedOperationException("ItemCompleteUseEvent.itemStack not implemented");
    }

    @HostAccess.Export
    public Object source() {
        throw new UnsupportedOperationException("ItemCompleteUseEvent.source not implemented");
    }
}
