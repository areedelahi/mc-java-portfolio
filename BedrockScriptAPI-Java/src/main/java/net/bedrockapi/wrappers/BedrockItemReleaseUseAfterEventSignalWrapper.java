package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockItemReleaseUseAfterEventSignalWrapper {

    public BedrockItemReleaseUseAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ItemReleaseUseAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ItemReleaseUseAfterEventSignal.unsubscribe not implemented");
    }
}
