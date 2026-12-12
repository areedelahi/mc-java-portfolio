package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPlayerSwingStartAfterEventSignalWrapper {

    public BedrockPlayerSwingStartAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("PlayerSwingStartAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PlayerSwingStartAfterEventSignal.unsubscribe not implemented");
    }
}
