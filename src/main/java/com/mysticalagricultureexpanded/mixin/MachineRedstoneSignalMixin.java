package com.mysticalagricultureexpanded.mixin;

import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * MA's Harvester and Soulium Spawner already pause on a redstone signal, checking it every tick. With
 * {@code Machines.cacheRedstoneSignal} they read the remembered signal instead ({@link MachineRedstone}).
 */
@Mixin({HarvesterTileEntity.class, SouliumSpawnerTileEntity.class})
public abstract class MachineRedstoneSignalMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;hasNeighborSignal(Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean mysticalagricultureexpanded$cachedSignal(Level level, BlockPos pos, Operation<Boolean> original) {
        return ModConfigs.machinesCacheRedstoneSignal() ? MachineRedstone.isPowered(level, pos) : original.call(level, pos);
    }
}
