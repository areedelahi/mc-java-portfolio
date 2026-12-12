package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEnchantInfoWrapper {

    public BedrockEnchantInfoWrapper() {}

    @HostAccess.Export
    public String enchantment() {
        throw new UnsupportedOperationException("EnchantInfo.enchantment not implemented");
    }

    @HostAccess.Export
    public Object range() {
        throw new UnsupportedOperationException("EnchantInfo.range not implemented");
    }
}
