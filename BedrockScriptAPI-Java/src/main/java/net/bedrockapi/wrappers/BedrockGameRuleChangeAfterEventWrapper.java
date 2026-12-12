package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockGameRuleChangeAfterEventWrapper {

    public BedrockGameRuleChangeAfterEventWrapper() {}

    @HostAccess.Export
    public Object rule() {
        throw new UnsupportedOperationException("GameRuleChangeAfterEvent.rule not implemented");
    }

    @HostAccess.Export
    public Object value() {
        throw new UnsupportedOperationException("GameRuleChangeAfterEvent.value not implemented");
    }
}
