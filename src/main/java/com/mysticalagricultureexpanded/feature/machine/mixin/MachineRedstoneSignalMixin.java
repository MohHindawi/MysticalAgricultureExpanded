package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * MA's Harvester and Soulium Spawner already pause on a redstone signal, checking it every tick. They ask
 * {@link MachineRedstone} instead, which follows their redstone mode under full redstone control and reads the
 * remembered signal with {@code Machines.cacheRedstoneSignal}. Otherwise it's the same check as theirs.
 */
@Mixin({HarvesterTileEntity.class, SouliumSpawnerTileEntity.class})
public abstract class MachineRedstoneSignalMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;hasNeighborSignal(Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean mysticalagricultureexpanded$redstoneControl(Level level, BlockPos pos, Operation<Boolean> original) {
        return MachineRedstone.isPaused(level, pos, true);
    }
}
