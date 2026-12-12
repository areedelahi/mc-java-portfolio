package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockRandomDifficultyChanceConditionWrapper {

    public BedrockRandomDifficultyChanceConditionWrapper() {}

    @HostAccess.Export
    public Object chances() {
        throw new UnsupportedOperationException("RandomDifficultyChanceCondition.chances not implemented");
    }
}
