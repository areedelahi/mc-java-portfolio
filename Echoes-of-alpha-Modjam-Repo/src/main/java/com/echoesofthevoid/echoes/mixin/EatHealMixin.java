package com.echoesofthevoid.echoes.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class EatHealMixin {

    @Inject(method = "finishUsingItem", at = @At("HEAD"))
    private void echoes_directHeal(ItemStack stack, Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        if (entity == null || level.isClientSide()) return;
        String dim = level.dimension().identifier().toString();

        if (dim.equals("echoes_of_the_void:alpha_era")) {
            if (entity instanceof Player player) {
                FoodProperties food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
                if (food != null) {
                    player.heal((float) food.nutrition());
                }
            }
        }
    }
}
