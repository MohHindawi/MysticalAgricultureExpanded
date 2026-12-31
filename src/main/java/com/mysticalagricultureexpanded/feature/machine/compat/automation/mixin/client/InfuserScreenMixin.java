package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.blakebr0.mysticalautomation.client.screen.InfuserScreen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.client.AutomationScreenLayouts;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Leaves the Insanium slot, its progress bar and its selection button off the rearranged Infuser screen when it
 * can't make Insanium essence ({@link AutomationScreenLayouts#hidesInsaniumSlot}), so the essence row ends at
 * Supremium. Only applied when Mystical Automation is installed.
 */
@Mixin(InfuserScreen.class)
public abstract class InfuserScreenMixin extends BaseContainerScreen<AbstractContainerMenu> {
    private InfuserScreenMixin() {
        super(null, null, null, null, 0, 0);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mysticalagricultureexpanded$hideInsaniumSlot(CallbackInfo ci) {
        AutomationScreenLayouts.hideInsaniumSlot(this.menu);
    }

    /** How many essences get a progress bar (and, but for Inferium, a selection button). */
    @ModifyExpressionValue(method = "init", at = @At(value = "CONSTANT", args = "intValue=6"))
    private int mysticalagricultureexpanded$essenceCount(int count) {
        return AutomationScreenLayouts.hidesInsaniumSlot() ? count - 1 : count;
    }
}
