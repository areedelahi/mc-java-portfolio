package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockLootingEnchantFunctionWrapper {

    public BedrockLootingEnchantFunctionWrapper() {}

    @HostAccess.Export
    public Object count() {
        throw new UnsupportedOperationException("LootingEnchantFunction.count not implemented");
    }
}
