package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockPressurePlatePopAfterEventSignalWrapper {

    public BedrockPressurePlatePopAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("PressurePlatePopAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("PressurePlatePopAfterEventSignal.unsubscribe not implemented");
    }
}
