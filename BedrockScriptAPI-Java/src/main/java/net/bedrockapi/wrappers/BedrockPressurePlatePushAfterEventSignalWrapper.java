package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPressurePlatePushAfterEventSignalWrapper {

    public BedrockPressurePlatePushAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("PressurePlatePushAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PressurePlatePushAfterEventSignal.unsubscribe not implemented");
    }
}
