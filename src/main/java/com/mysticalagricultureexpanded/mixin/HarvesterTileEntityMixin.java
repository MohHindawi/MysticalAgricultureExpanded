package com.mysticalagricultureexpanded.mixin;

import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mysticalagricultureexpanded.config.ModConfigs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Fixes MA's Harvester creating items, configurable with {@code Machines.fixHarvesterItemDuplication}. If MA changes
 * this method, the injection fails loudly at startup (defaultRequire = 1).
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
}
