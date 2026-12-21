package com.mysticalagricultureexpanded.compat.automation.mixin.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.blakebr0.mysticalautomation.client.screen.InfuserScreen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mysticalagricultureexpanded.client.MachineScreenLayout;
import com.mysticalagricultureexpanded.compat.automation.client.AutomationScreenLayouts;
import com.mysticalagricultureexpanded.mixin.SlotAccessor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Leaves the Insanium slot, its progress bar and its selection button off the rearranged Infuser screen when the
 * Infuser can't make Insanium essence ({@link AutomationScreenLayouts#infusesInsanium}), so the essence row ends at
 * Supremium. Only applied when Mystical Automation is installed.
 */
@Mixin(InfuserScreen.class)
public abstract class InfuserScreenMixin extends BaseContainerScreen<AbstractContainerMenu> {
    /** The Insanium slot in the Infuser's menu, after the upgrade, crystal and five MA essence slots. */
    @Unique
    private static final int INSANIUM_SLOT = 7;
    /** Far outside any window, where a slot can't be seen, hovered or clicked. */
    @Unique
    private static final int OUT_OF_SIGHT = -10_000;

    private InfuserScreenMixin() {
        super(null, null, null, null, 0, 0);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mysticalagricultureexpanded$hideInsaniumSlot(CallbackInfo ci) {
        if (this.mysticalagricultureexpanded$hidesInsanium()) {
            var slot = (SlotAccessor) this.menu.slots.get(INSANIUM_SLOT);
            slot.mysticalagricultureexpanded$setX(OUT_OF_SIGHT);
            slot.mysticalagricultureexpanded$setY(OUT_OF_SIGHT);
        }
    }

    /** How many essences get a progress bar (and, but for Inferium, a selection button). */
    @ModifyExpressionValue(method = "init", at = @At(value = "CONSTANT", args = "intValue=6"))
    private int mysticalagricultureexpanded$essenceCount(int count) {
        return this.mysticalagricultureexpanded$hidesInsanium() ? count - 1 : count;
    }

    @Unique
    private boolean mysticalagricultureexpanded$hidesInsanium() {
        return MachineScreenLayout.of(this) != null && !AutomationScreenLayouts.infusesInsanium();
    }
}
