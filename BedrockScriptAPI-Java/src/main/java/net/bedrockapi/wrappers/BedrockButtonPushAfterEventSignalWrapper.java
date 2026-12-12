package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockButtonPushAfterEventSignalWrapper {

    public BedrockButtonPushAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("ButtonPushAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("ButtonPushAfterEventSignal.unsubscribe not implemented");
    }
}
