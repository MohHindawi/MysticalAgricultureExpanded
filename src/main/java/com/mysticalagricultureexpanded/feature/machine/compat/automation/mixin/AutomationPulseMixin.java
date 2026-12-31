package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FarmerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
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
 * Tells {@link MachineRedstone} when one of Mystical Automation's machines finishes an operation, for pulse mode, the
 * same way as {@code MachinePulseMixin} does for MA's. The Infuser's is in {@code InfuserTileEntityMixin}.
 */
@Mixin({FarmerTileEntity.class, CrafterTileEntity.class, InfusionAltarnatorTileEntity.class, AwakeningAltarnatorTileEntity.class,
        EnchanternatorTileEntity.class, FertilizerTileEntity.class})
public abstract class AutomationPulseMixin {
    @Definition(id = "getOperationTime", method = {
            "Lcom/blakebr0/mysticalautomation/tileentity/FarmerTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/CrafterTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/InfusionAltarnatorTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/AwakeningAltarnatorTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/EnchanternatorTileEntity;getOperationTime()I",
            "Lcom/blakebr0/mysticalautomation/tileentity/FertilizerTileEntity;getOperationTime()I"
    })
    @Expression("? >= ?.getOperationTime()")
    @ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean mysticalagricultureexpanded$operationDone(boolean done, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        if (done)
            MachineRedstone.onOperationDone(level, pos);

        return done;
    }
}
