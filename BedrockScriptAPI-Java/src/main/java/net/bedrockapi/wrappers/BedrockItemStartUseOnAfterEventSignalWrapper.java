package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemStartUseOnAfterEventSignalWrapper {

    public BedrockItemStartUseOnAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ItemStartUseOnAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ItemStartUseOnAfterEventSignal.unsubscribe not implemented");
    }
}
