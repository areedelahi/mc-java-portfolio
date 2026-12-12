package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEnchantmentWrapper {

    public BedrockEnchantmentWrapper() {}

    @HostAccess.Export
    public double level() {
        throw new UnsupportedOperationException("Enchantment.level not implemented");
    }

    @HostAccess.Export
    public Object type() {
        throw new UnsupportedOperationException("Enchantment.type not implemented");
    }
}
