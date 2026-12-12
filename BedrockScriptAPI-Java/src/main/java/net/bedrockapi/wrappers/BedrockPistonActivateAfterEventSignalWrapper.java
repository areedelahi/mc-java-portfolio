package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPistonActivateAfterEventSignalWrapper {

    public BedrockPistonActivateAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("PistonActivateAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PistonActivateAfterEventSignal.unsubscribe not implemented");
    }
}
