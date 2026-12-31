package com.mysticalagricultureexpanded.feature.machine.mixin.client;

import com.blakebr0.cucumber.client.screen.widget.ProgressArrowWidget;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Keeps Cucumber's progress arrow, on Mystical Automation's machine screens, within its width, as
 * {@link ProgressScaleMixin} does for MA's.
 */
@Mixin(ProgressArrowWidget.class)
public abstract class ProgressArrowWidgetMixin {
    @ModifyReturnValue(method = "getProgressScaled", at = @At("RETURN"))
    private int mysticalagricultureexpanded$clampProgress(int scaled) {
        var width = ((AbstractWidget) (Object) this).getWidth();
        return ModConfigs.machinesFixProgressOverflow() ? Math.clamp(scaled, 0, width) : scaled;
    }
}
