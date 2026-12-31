package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.feature.machine.sides.AutoTransfer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets {@link AutoTransfer} move items in and out of MA's machines at the start of each tick, before anything can stop it. */
@Mixin({EssenceFurnaceTileEntity.class, ReprocessorTileEntity.class, SoulExtractorTileEntity.class, OreInfuserTileEntity.class,
        SouliumSpawnerTileEntity.class, HarvesterTileEntity.class})
public abstract class MachineAutoTransferMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private static void mysticalagricultureexpanded$autoTransfer(CallbackInfo ci, @Local(argsOnly = true) Level level,
                                                                 @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) BlockState state) {
        AutoTransfer.tick(level, pos, state);
    }
}
