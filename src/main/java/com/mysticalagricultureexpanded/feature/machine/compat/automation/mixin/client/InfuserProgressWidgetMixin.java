package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin.client;

import com.blakebr0.mysticalautomation.client.screen.widget.InfuserProgressWidget;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keeps the progress bars of Mystical Automation's Infuser within their width, as {@code ProgressScaleMixin} does for MA's arrows. */
@Mixin(InfuserProgressWidget.class)
public abstract class InfuserProgressWidgetMixin {
    @ModifyReturnValue(method = "getProgressScaled", at = @At("RETURN"))
    private int mysticalagricultureexpanded$clampProgress(int scaled) {
        var width = ((AbstractWidget) (Object) this).getWidth();
        return ModConfigs.machinesFixProgressOverflow() ? Math.clamp(scaled, 0, width) : scaled;
    }
}
