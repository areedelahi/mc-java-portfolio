package com.echoesofthevoid.echoes.mixin;

import com.echoesofthevoid.echoes.block.EchoesBlocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {

    @Shadow @Final private ContainerLevelAccess access;

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    public void onStillValid(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (this.access != ContainerLevelAccess.NULL) {
            boolean valid = this.access.evaluate((level, pos) -> {
                return level.getBlockState(pos).is(EchoesBlocks.ALPHA_CRAFTING_TABLE) && player.distanceToSqr((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) <= 64.0;
            }, true);

            if (valid) {
                cir.setReturnValue(true);
            }
        }
    }
}
