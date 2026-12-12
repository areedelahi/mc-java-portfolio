package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEntityHitBlockAfterEventSignalWrapper {

    public BedrockEntityHitBlockAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("EntityHitBlockAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("EntityHitBlockAfterEventSignal.unsubscribe not implemented");
    }
}
