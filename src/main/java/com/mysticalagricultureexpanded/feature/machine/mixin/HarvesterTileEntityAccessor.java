package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The index in its area of the block MA's Harvester checked last, for its working area. */
@Mixin(HarvesterTileEntity.class)
public interface HarvesterTileEntityAccessor {
    @Accessor("lastScanIndex")
    int mysticalagricultureexpanded$getLastScanIndex();
}
