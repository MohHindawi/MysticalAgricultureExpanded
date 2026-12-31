package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FarmerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.feature.machine.sides.AutoTransfer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets {@link AutoTransfer} move items in and out of Mystical Automation's machines at the start of each tick, before anything can stop it. */
@Mixin({FarmerTileEntity.class, FertilizerTileEntity.class, InfuserTileEntity.class, CrafterTileEntity.class,
        InfusionAltarnatorTileEntity.class, AwakeningAltarnatorTileEntity.class, EnchanternatorTileEntity.class})
public abstract class AutomationAutoTransferMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private static void mysticalagricultureexpanded$autoTransfer(CallbackInfo ci, @Local(argsOnly = true) Level level,
                                                                 @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) BlockState state) {
        AutoTransfer.tick(level, pos, state);
    }
}
