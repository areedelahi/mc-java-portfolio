package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootItemFunctionWrapper {

    public BedrockLootItemFunctionWrapper() {}

    @HostAccess.Export
    public Object conditions() {
        throw new UnsupportedOperationException("LootItemFunction.conditions not implemented");
    }
}
