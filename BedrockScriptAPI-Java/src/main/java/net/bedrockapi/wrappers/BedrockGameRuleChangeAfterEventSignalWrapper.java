package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockGameRuleChangeAfterEventSignalWrapper {

    public BedrockGameRuleChangeAfterEventSignalWrapper() {}

    @HostAccess.Export
    public Object subscribe(Object callback) {
        throw new UnsupportedOperationException("GameRuleChangeAfterEventSignal.subscribe not implemented");
    }

    @HostAccess.Export
    public void unsubscribe(Object callback) {
        throw new UnsupportedOperationException("GameRuleChangeAfterEventSignal.unsubscribe not implemented");
    }
}
