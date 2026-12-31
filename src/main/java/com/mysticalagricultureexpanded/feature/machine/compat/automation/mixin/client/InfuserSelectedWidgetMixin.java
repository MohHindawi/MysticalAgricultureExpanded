package com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin.client;

import com.blakebr0.cucumber.client.screen.button.IconButton;
import com.blakebr0.mysticalautomation.client.screen.widget.InfuserSelectedWidget;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.function.BooleanSupplier;

/**
 * With {@code Machines.rearrangeScreens}, shows the Infuser's selected essence button in green instead of black, so it
 * reads as on. Hovered, it's white as before. Only applied when Mystical Automation is installed.
 */
@Mixin(InfuserSelectedWidget.class)
public abstract class InfuserSelectedWidgetMixin extends IconButton {
    @Unique
    private static final int SELECTED_COLOR = 0xFF3FA93F;

    @Shadow
    @Final
    private BooleanSupplier isSelected;

    private InfuserSelectedWidgetMixin() {
        super(0, 0, 0, 0, 0, 0, null);
    }

    /** The button's texture is a 6 by 6 square with an empty row below it. */
    @Override
    public void extractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTicks) {
        if (ModConfigs.machinesRearrangeScreens() && !this.isHovered() && this.isSelected.getAsBoolean())
            gfx.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height - 1, SELECTED_COLOR);
        else
            super.extractContents(gfx, mouseX, mouseY, partialTicks);
    }
}
