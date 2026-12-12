package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockDataDrivenEntityTriggerAfterEventSignalWrapper {

    public BedrockDataDrivenEntityTriggerAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object callback() {
        throw new UnsupportedOperationException("DataDrivenEntityTriggerAfterEventSignal.callback not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("DataDrivenEntityTriggerAfterEventSignal.unsubscribe not implemented");
    }
}
