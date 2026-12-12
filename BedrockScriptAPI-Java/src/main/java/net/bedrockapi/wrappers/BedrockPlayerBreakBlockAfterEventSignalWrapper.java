package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerBreakBlockAfterEventSignalWrapper {

    public BedrockPlayerBreakBlockAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerBreakBlockAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerBreakBlockAfterEventSignal.unsubscribe not implemented");
    }
}
