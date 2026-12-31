package com.mysticalagricultureexpanded.feature.accelerator.mixin;

import com.blakebr0.mysticalagriculture.block.GrowthAcceleratorBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the range of one of MA's Growth Accelerators, which it keeps private. */
@Mixin(GrowthAcceleratorBlock.class)
public interface GrowthAcceleratorBlockAccessor {
    @Accessor("range")
    int mysticalagricultureexpanded$getRange();
}
