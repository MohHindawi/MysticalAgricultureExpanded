package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fixes MA's Harvester creating items, configurable with {@code Machines.fixHarvesterItemDuplication}, and tells
 * {@link MachineRedstone} when it finishes an operation, for pulse mode. If MA changes these methods, the injections
 * fail loudly at startup (defaultRequire = 1).
 */
@Mixin(HarvesterTileEntity.class)
public abstract class HarvesterTileEntityMixin {
    /**
     * {@code addItemToInventory} tops up matching slots first, counting down {@code remaining}, but then fills the
     * first empty slot with the drop's full count instead of what's left, creating the part already merged.
     */
    @ModifyExpressionValue(method = "addItemToInventory",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;count()I"))
    private int mysticalagricultureexpanded$insertOnlyRemaining(int count, @Local(ordinal = 0) int remaining) {
        return ModConfigs.harvesterFixesDuplication() ? remaining : count;
    }

    /** An operation is checking one block of its area, which starts once {@code progress > operation time}. */
    @Definition(id = "progress", field = "Lcom/blakebr0/mysticalagriculture/tileentity/HarvesterTileEntity;progress:I")
    @Expression("?.progress > ?")
    @ModifyExpressionValue(method = "tick", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean mysticalagricultureexpanded$operationDone(boolean done, @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        if (done)
            MachineRedstone.onOperationDone(level, pos);

        return done;
    }
}
