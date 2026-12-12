package net.bedrockapi.wrappers;

import org.graalvm.polyglot.HostAccess;

public class BedrockEnchantmentTypeWrapper {

    public final net.minecraft.world.item.enchantment.Enchantment enchantment;

    public BedrockEnchantmentTypeWrapper(net.minecraft.world.item.enchantment.Enchantment enchantment) {
        this.enchantment = enchantment;
    }

    @HostAccess.Export
    public String id() {
        throw new UnsupportedOperationException("EnchantmentType.id not implemented");
    }

    @HostAccess.Export
    public double maxLevel() {
        throw new UnsupportedOperationException("EnchantmentType.maxLevel not implemented");
    }
}
