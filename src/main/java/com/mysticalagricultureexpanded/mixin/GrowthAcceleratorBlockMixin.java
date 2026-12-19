package com.mysticalagricultureexpanded.mixin;

import com.blakebr0.mysticalagriculture.block.GrowthAcceleratorBlock;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.DenseAcceleratorStack;
import com.mysticalagricultureexpanded.lib.GrowthAccelerators;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes MA's normal Growth Accelerators skip plants that a Dense Growth Accelerator is boosting.
 * <p>
 * This replaces MA's tick with an equivalent one (same target search, same single random tick, same reschedule) so the
 * column is only scanned once. When the override is turned off in the config (or Dense Growth Accelerators are
 * disabled), it returns straight away and MA's own tick runs unchanged. If MA changes this method, the injection fails
 * loudly at startup (defaultRequire = 1) instead of silently misbehaving.
 */
@Mixin(GrowthAcceleratorBlock.class)
public abstract class GrowthAcceleratorBlockMixin {
    @Shadow @Final private int range;

    @Shadow
    private static int getTickRate() {
        throw new AssertionError();
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void mysticalagricultureexpanded$tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (!ModConfigs.denseAcceleratorsOverrideNormal()) return;

        var target = GrowthAccelerators.findTarget(level, pos, this.range);

        if (target != null && !DenseAcceleratorStack.isBoosting(level, target)) {
            level.getBlockState(target).randomTick(level, target, random);
        }

        level.scheduleTick(pos, (Block) (Object) this, getTickRate());
        ci.cancel();
    }
}
