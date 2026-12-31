package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin;

import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tells {@link MachineRedstone} when Mystical Automation's Infuser finishes an operation, for pulse mode. Its
 * {@code progress >= operation time} check also passes while the output is blocked, so this waits for the output check
 * that follows it, its only {@code canCombine} call.
 */
@Mixin(InfuserTileEntity.class)
public abstract class InfuserTileEntityMixin {
    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE",
            target = "Lcom/blakebr0/cucumber/helper/ItemResourceHelper;canCombine(Lcom/blakebr0/cucumber/inventory/CItemStacksHandler;ILnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean mysticalagricultureexpanded$operationDone(boolean done, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        if (done)
            MachineRedstone.onOperationDone(level, pos);

        return done;
    }
}
