package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLeverActionAfterEventSignalWrapper {

    public BedrockLeverActionAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("LeverActionAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("LeverActionAfterEventSignal.unsubscribe not implemented");
    }
}
