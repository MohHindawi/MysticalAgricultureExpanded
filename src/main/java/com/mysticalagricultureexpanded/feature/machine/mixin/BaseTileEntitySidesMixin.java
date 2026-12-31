package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.cucumber.tileentity.BaseTileEntity;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSideState;
import com.mysticalagricultureexpanded.feature.machine.sides.SideStateHolder;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Gives every Cucumber block entity a {@link MachineSideState}, created on first use, so only machines with configured
 * sides ever get one.
 */
@Mixin(BaseTileEntity.class)
public abstract class BaseTileEntitySidesMixin implements SideStateHolder {
    @Unique
    private @Nullable MachineSideState mysticalagricultureexpanded$sideState;

    @Override
    public MachineSideState mysticalagricultureexpanded$sideState() {
        if (this.mysticalagricultureexpanded$sideState == null)
            this.mysticalagricultureexpanded$sideState = new MachineSideState();

        return this.mysticalagricultureexpanded$sideState;
    }
}
