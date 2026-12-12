package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerBreakBlockBeforeEventSignalWrapper {

    public BedrockPlayerBreakBlockBeforeEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerBreakBlockBeforeEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerBreakBlockBeforeEventSignal.unsubscribe not implemented");
    }
}
