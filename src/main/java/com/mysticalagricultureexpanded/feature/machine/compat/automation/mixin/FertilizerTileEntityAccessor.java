package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The index in its area of the block Mystical Automation's Fertilizer checked last, for its working area. */
@Mixin(FertilizerTileEntity.class)
public interface FertilizerTileEntityAccessor {
    @Accessor("lastScanIndex")
    int mysticalagricultureexpanded$getLastScanIndex();
}
