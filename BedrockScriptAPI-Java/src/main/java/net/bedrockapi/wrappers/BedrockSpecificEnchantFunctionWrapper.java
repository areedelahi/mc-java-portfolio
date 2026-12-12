package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockSpecificEnchantFunctionWrapper {

    public BedrockSpecificEnchantFunctionWrapper() {}

    @HostAccess.Export
    public Object enchantments() {
        throw new UnsupportedOperationException("SpecificEnchantFunction.enchantments not implemented");
    }
}
