package com.echoesofthevoid.echoes.registry;

import com.echoesofthevoid.echoes.item.EchoesItems;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModCreativeTabs {
    public static final CreativeModeTab ALPHA_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_era"),
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.echoes_of_the_void.alpha_era"))
                    .icon(() -> new ItemStack(EchoesItems.ALPHA_DIAMOND_SWORD))
                    .displayItems((parameters, output) -> {
                        BuiltInRegistries.ITEM.forEach(item -> {
                            Identifier id = BuiltInRegistries.ITEM.getKey(item);
                            if (id != null && id.getNamespace().equals("echoes_of_the_void")) {
                                output.accept(item);
                            }
                        });
                    })
                    .build()
    );

    public static void initialize() {
    }
}
