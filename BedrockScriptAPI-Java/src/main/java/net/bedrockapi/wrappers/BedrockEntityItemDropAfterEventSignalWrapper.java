package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityItemDropAfterEventSignalWrapper {

    public BedrockEntityItemDropAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EntityItemDropAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityItemDropAfterEventSignal.unsubscribe not implemented");
    }
}
