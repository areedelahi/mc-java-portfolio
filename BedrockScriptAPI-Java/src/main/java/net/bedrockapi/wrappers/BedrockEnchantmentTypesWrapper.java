package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEnchantmentTypesWrapper {

    public final java.lang.Object dummy;

    public BedrockEnchantmentTypesWrapper(java.lang.Object dummy) {
        this.dummy = dummy;
    }

    @HostAccess.Export
    public Object get(String enchantmentId) {
        throw new UnsupportedOperationException("EnchantmentTypes.get not implemented");
    }

    @HostAccess.Export
    public Object getAll() {
        throw new UnsupportedOperationException("EnchantmentTypes.getAll not implemented");
    }
}
