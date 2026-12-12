package com.echoesofthevoid.echoes.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class InstantEatMixin {

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void echoes_instantEat(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (entity == null) return;
        String dim = entity.level().dimension().identifier().toString();
        if (!dim.equals("echoes_of_the_void:alpha_era")) return;

        ItemStack stack = (ItemStack)(Object) this;
        FoodProperties food = stack.get(net.minecraft.core.component.DataComponents.FOOD);
        if (food != null) {
            cir.setReturnValue(1); 
        }
    }
}
