package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.cucumber.tileentity.BaseTileEntity;
import com.mysticalagricultureexpanded.feature.machine.redstone.RedstoneSignalCache;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Gives every Cucumber block entity a remembered redstone signal ({@link RedstoneSignalCache}). Only the machines in
 * {@code MachineRedstone} ever read it; for the rest it stays empty.
 */
@Mixin(BaseTileEntity.class)
public abstract class BaseTileEntityRedstoneMixin implements RedstoneSignalCache {
    /** {@code null} until checked, and again after a neighbor changes. Not saved: a loaded block checks once. */
    @Unique
    private @Nullable Boolean mysticalagricultureexpanded$neighborSignal;

    @Override
    public boolean mysticalagricultureexpanded$hasNeighborSignal() {
        if (this.mysticalagricultureexpanded$neighborSignal == null) {
            var self = (BaseTileEntity) (Object) this;
            var level = self.getLevel();

            if (level == null)
                return false;

            this.mysticalagricultureexpanded$neighborSignal = level.hasNeighborSignal(self.getBlockPos());
        }

        return this.mysticalagricultureexpanded$neighborSignal;
    }

    @Override
    public void mysticalagricultureexpanded$forgetNeighborSignal() {
        this.mysticalagricultureexpanded$neighborSignal = null;
    }
}
