package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.debug.DebugLogging;
import com.echoesofthevoid.echoes.item.EchoesItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public class CraftingMenuRecipeMixin {

    @Inject(method = "slotChangedCraftingGrid", at = @At("RETURN"))
    private static void onSlotChangedCraftingGrid(AbstractContainerMenu menu, ServerLevel level, Player player, CraftingContainer container, ResultContainer result, RecipeHolder<CraftingRecipe> recipe, CallbackInfo ci) {
        String dim = level.dimension().identifier().toString();
        if (dim.equals("echoes_of_the_void:alpha_era")) {
            ItemStack output = result.getItem(0);
            if (!output.isEmpty()) {
                TagKey<Item> alphaTag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("echoes_of_the_void", "alpha_items"));
                Item alphaItem = EchoesItems.ALPHA_ITEM_MAP.get(output.getItem());
                if (alphaItem != null) {
                    output = new ItemStack(alphaItem, output.getCount());
                    result.setItem(0, output);
                    menu.setRemoteSlot(0, output);
                    if (player instanceof ServerPlayer sp) {
                        sp.connection.send(new ClientboundContainerSetSlotPacket(
                            menu.containerId, menu.incrementStateId(), 0, output));
                    }
                    DebugLogging.debug("Translated vanilla crafting result for {} to {}.",
                        player.getName().getString(), alphaItem);
                }
                DebugLogging.debug("Crafting input from {} in {} resolved to {} (allowed={}).",
                    player.getName().getString(), dim, output.getItem(), output.is(alphaTag));
                if (!output.is(alphaTag)) {

                    result.setItem(0, ItemStack.EMPTY);
                    menu.setRemoteSlot(0, ItemStack.EMPTY);
                    if (player instanceof ServerPlayer sp) {
                        sp.connection.send(new ClientboundContainerSetSlotPacket(menu.containerId, menu.incrementStateId(), 0, ItemStack.EMPTY));
                    }
                }
            }
        }
    }
}
