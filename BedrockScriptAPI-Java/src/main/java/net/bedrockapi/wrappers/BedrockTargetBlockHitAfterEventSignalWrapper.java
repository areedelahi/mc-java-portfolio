package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockTargetBlockHitAfterEventSignalWrapper {

    public BedrockTargetBlockHitAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("TargetBlockHitAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("TargetBlockHitAfterEventSignal.unsubscribe not implemented");
    }
}
