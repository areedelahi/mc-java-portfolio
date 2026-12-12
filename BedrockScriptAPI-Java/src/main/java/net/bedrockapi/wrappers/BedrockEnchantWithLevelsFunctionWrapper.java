package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEnchantWithLevelsFunctionWrapper {

    public BedrockEnchantWithLevelsFunctionWrapper() {}

    @HostAccess.Export
    public Object levels() {
        throw new UnsupportedOperationException("EnchantWithLevelsFunction.levels not implemented");
    }

    @HostAccess.Export
    public boolean treasure() {
        throw new UnsupportedOperationException("EnchantWithLevelsFunction.treasure not implemented");
    }
}
