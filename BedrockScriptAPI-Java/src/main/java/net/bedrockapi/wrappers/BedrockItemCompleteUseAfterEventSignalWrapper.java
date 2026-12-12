package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemCompleteUseAfterEventSignalWrapper {

    public BedrockItemCompleteUseAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ItemCompleteUseAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ItemCompleteUseAfterEventSignal.unsubscribe not implemented");
    }
}
