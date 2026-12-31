package com.mysticalagricultureexpanded.feature.tinkering.mixin;

import com.blakebr0.cucumber.inventory.slot.CSlot;
import com.blakebr0.mysticalagriculture.container.slot.ElementSlot;
import com.blakebr0.mysticalagriculture.container.slot.TinkerableSlot;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mysticalagricultureexpanded.feature.tinkering.TinkeringTableRules;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Adds {@link TinkeringTableRules} to what the Tinkering Table's item and elemental essence slots take. Neither slot
 * has its own {@code mayPlace}, so this goes in Cucumber's slot they share, and leaves every other slot alone.
 */
@Mixin(CSlot.class)
public abstract class TinkeringTableSlotMixin {
    @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
    private boolean mysticalagricultureexpanded$tinkeringTableRules(boolean takes, ItemStack stack) {
        if (!takes)
            return false;

        Object slot = this;
        if (slot instanceof TinkerableSlot)
            return TinkeringTableRules.itemSlotTakes(stack.getItem());
        if (slot instanceof ElementSlot essenceSlot)
            return TinkeringTableRules.essenceSlotTakes(essenceSlot);
        return true;
    }
}
