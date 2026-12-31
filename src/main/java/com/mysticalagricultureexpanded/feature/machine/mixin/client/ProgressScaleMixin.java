package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.OreInfuserScreen;
import com.blakebr0.mysticalagriculture.client.screen.ReprocessorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SoulExtractorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.config.ModConfigs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps the progress arrow of MA's machine screens within its length, with {@code Machines.fixProgressOverflow}. A
 * machine given a faster upgrade while stopped part way through has more progress than its new operation time, and MA
 * drew the arrow that many times longer, across the screen and past it, until the machine ran again.
 */
@Mixin({EssenceFurnaceScreen.class, ReprocessorScreen.class, SoulExtractorScreen.class, OreInfuserScreen.class,
        SouliumSpawnerScreen.class})
public abstract class ProgressScaleMixin {
    @ModifyReturnValue(method = "getProgressScaled", at = @At("RETURN"))
    private int mysticalagricultureexpanded$clampProgress(int scaled, @Local(argsOnly = true) int pixels) {
        return ModConfigs.machinesFixProgressOverflow() ? Math.clamp(scaled, 0, pixels) : scaled;
    }
}
