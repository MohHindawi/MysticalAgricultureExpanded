package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mystical Automation's Fertilizer already pauses on a redstone signal, checking it every tick. It asks
 * {@link MachineRedstone} instead, the same way as {@code MachineRedstoneSignalMixin} does for MA's Harvester.
 */
@Mixin(FertilizerTileEntity.class)
public abstract class FertilizerTileEntityMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;hasNeighborSignal(Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean mysticalagricultureexpanded$redstoneControl(Level level, BlockPos pos, Operation<Boolean> original) {
        return MachineRedstone.isPaused(level, pos, true);
    }
}
