package com.mysticalagricultureexpanded.feature.tinkering.mixin;

import com.blakebr0.mysticalagriculture.augment.AbsorptionAugment;
import com.mysticalagricultureexpanded.feature.tinkering.HighestAugmentWins;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips an Absorption augment while the player wears a higher one, so the higher one sets the shared timer and gives
 * its level, wherever it is (see {@link HighestAugmentWins}).
 */
@Mixin(AbsorptionAugment.class)
public abstract class AbsorptionAugmentMixin {
    @Inject(method = "onArmorTick", at = @At("HEAD"), cancellable = true)
    private void mysticalagricultureexpanded$highestWins(ItemStack stack, ServerLevel level, Player player, CallbackInfo ci) {
        if (HighestAugmentWins.outranked((AbsorptionAugment) (Object) this, player))
            ci.cancel();
    }
}
