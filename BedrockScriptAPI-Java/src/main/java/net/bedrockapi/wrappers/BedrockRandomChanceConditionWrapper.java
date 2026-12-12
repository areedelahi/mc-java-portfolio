package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRandomChanceConditionWrapper {

    public BedrockRandomChanceConditionWrapper() {}

    @HostAccess.Export
    public double chance() {
        throw new UnsupportedOperationException("RandomChanceCondition.chance not implemented");
    }
}
