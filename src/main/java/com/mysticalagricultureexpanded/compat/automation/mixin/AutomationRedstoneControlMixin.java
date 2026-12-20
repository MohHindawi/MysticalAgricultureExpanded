package com.mysticalagricultureexpanded.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FarmerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.lib.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes Mystical Automation's machines that ignore redstone pause on a signal ({@link MachineRedstone},
 * {@code Machines.redstoneControl}), the same way as {@code MachineRedstoneControlMixin} does for MA's.
 */
@Mixin({FarmerTileEntity.class, InfuserTileEntity.class, CrafterTileEntity.class, InfusionAltarnatorTileEntity.class,
        AwakeningAltarnatorTileEntity.class, EnchanternatorTileEntity.class})
public abstract class AutomationRedstoneControlMixin {
    @Definition(id = "getAmountAsInt", method = "Lcom/blakebr0/cucumber/energy/CEnergyStorage;getAmountAsInt()I")
    @Definition(id = "getFuelUsage", method = {
            "Lcom/blakebr0/mysticalautomation/tileentity/FarmerTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/InfuserTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/CrafterTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/InfusionAltarnatorTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/AwakeningAltarnatorTileEntity;getFuelUsage()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/EnchanternatorTileEntity;getFuelUsage()I"
    })
    @Expression("?.getAmountAsInt() >= ?.getFuelUsage()")
    @ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean mysticalagricultureexpanded$pauseWhenPowered(boolean canWork, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        return canWork && !MachineRedstone.isPausedByRedstone(level, pos, false);
    }
}
