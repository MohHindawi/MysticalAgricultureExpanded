package com.mysticalagricultureexpanded.feature.wateringcan.mixin;

import com.blakebr0.cucumber.item.BaseWateringCanItem;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.feature.wateringcan.EmptyWateringCanMessage;
import com.mysticalagricultureexpanded.feature.wateringcan.WateringCanGrowthParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cucumber's watering can, which MA's basic Watering Can is (its essence cans override {@code use}, see
 * {@code EssenceWateringCanItemMixin}): the empty-can message ({@link EmptyWateringCanMessage}) and the sparkles on
 * the plants it ticks ({@link WateringCanGrowthParticles}).
 */
@Mixin(BaseWateringCanItem.class)
public abstract class BaseWateringCanItemMixin {
    @Inject(method = "use", at = @At("RETURN"))
    private void mysticalagricultureexpanded$sayWhenEmpty(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        EmptyWateringCanMessage.afterUse(player, player.getItemInHand(hand), cir.getReturnValue());
    }

    /** Each growth tick {@code doWater} gives a block around the one the can points at, in its second loop. */
    @WrapOperation(method = "lambda$doWater$1", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private static void mysticalagricultureexpanded$showGrowthTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
        boolean shows = WateringCanGrowthParticles.shows(state);
        original.call(state, level, pos, random);
        if (shows)
            WateringCanGrowthParticles.show(level, pos);
    }
}
