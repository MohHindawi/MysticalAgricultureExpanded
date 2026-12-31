package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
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
 * Redstone control for MA's machines that ignore redstone in MA ({@link MachineRedstone}). Each of them has exactly one
 * {@code energy >= fuel usage} check gating its work; it fails while redstone pauses the machine. If MA changes it, the
 * injection fails loudly at startup (defaultRequire = 1).
 */
@Mixin({EssenceFurnaceTileEntity.class, ReprocessorTileEntity.class, SoulExtractorTileEntity.class, OreInfuserTileEntity.class})
public abstract class MachineRedstoneControlMixin {
    @Definition(id = "getAmountAsInt", method = "Lcom/blakebr0/cucumber/energy/CEnergyStorage;getAmountAsInt()I")
    @Definition(id = "getFuelUsage", method = {
            "Lcom/blakebr0/mysticalagriculture/tileentity/EssenceFurnaceTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/ReprocessorTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/SoulExtractorTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalagriculture/tileentity/OreInfuserTileEntity;getFuelUsage()I"
    })
    @Expression("?.getAmountAsInt() >= ?.getFuelUsage()")
    @ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean mysticalagricultureexpanded$redstoneControl(boolean canWork, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        return canWork && !MachineRedstone.isPaused(level, pos, false);
    }
}
