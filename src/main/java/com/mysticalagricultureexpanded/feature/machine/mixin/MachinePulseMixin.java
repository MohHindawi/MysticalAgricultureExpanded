package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tells {@link MachineRedstone} when one of MA's machines finishes an operation, for pulse mode. Each of them has
 * exactly one {@code progress >= operation time} check, which passes when it does. The Harvester's is in
 * {@code HarvesterTileEntityMixin}.
 */
@Mixin({EssenceFurnaceTileEntity.class, ReprocessorTileEntity.class, SoulExtractorTileEntity.class, OreInfuserTileEntity.class,
        SouliumSpawnerTileEntity.class})
public abstract class MachinePulseMixin {
    @Definition(id = "getOperationTime", method = {
            "Lcom/blakebr0/mysticalagriculture/tileentity/EssenceFurnaceTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/ReprocessorTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/SoulExtractorTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/OreInfuserTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/SouliumSpawnerTileEntity;getOperationTime()I"
    })
    @Expression("? >= ?.getOperationTime()")
    @ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean mysticalagricultureexpanded$operationDone(boolean done, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        if (done)
            MachineRedstone.onOperationDone(level, pos);

        return done;
    }
}
