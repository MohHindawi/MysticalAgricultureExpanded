package com.mysticalagricultureexpanded.feature.wateringcan.mixin;

import com.blakebr0.mysticalagriculture.item.EssenceWateringCanItem;
import com.mysticalagricultureexpanded.feature.wateringcan.EmptyWateringCanMessage;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** MA's essence watering cans, whose {@code use} replaces Cucumber's: the empty-can message ({@link EmptyWateringCanMessage}). */
@Mixin(EssenceWateringCanItem.class)
public abstract class EssenceWateringCanItemMixin {
    @Inject(method = "use", at = @At("RETURN"))
    private void mysticalagricultureexpanded$sayWhenEmpty(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        EmptyWateringCanMessage.afterUse(player, player.getItemInHand(hand), cir.getReturnValue());
    }
}
