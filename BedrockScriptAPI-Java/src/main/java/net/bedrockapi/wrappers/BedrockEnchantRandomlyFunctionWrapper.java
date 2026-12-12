package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEnchantRandomlyFunctionWrapper {

    public BedrockEnchantRandomlyFunctionWrapper() {}

    @HostAccess.Export
    public boolean treasure() {
        throw new UnsupportedOperationException("EnchantRandomlyFunction.treasure not implemented");
    }
}
