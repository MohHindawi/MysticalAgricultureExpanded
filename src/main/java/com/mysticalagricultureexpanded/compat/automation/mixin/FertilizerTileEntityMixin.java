package com.mysticalagricultureexpanded.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mystical Automation's Fertilizer already pauses on a redstone signal, checking it every tick. With
 * {@code Machines.cacheRedstoneSignal} it reads the remembered signal instead ({@link MachineRedstone}).
 */
@Mixin(FertilizerTileEntity.class)
public abstract class FertilizerTileEntityMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;hasNeighborSignal(Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean mysticalagricultureexpanded$cachedSignal(Level level, BlockPos pos, Operation<Boolean> original) {
        return ModConfigs.machinesCacheRedstoneSignal() ? MachineRedstone.isPowered(level, pos) : original.call(level, pos);
    }
}
