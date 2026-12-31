package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.cucumber.util.Formatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

import java.util.function.IntSupplier;

/**
 * The fuel left from the item burning, shown while the mouse is over the empty fuel slot, for {@link MachineScreenLayout}
 * in place of Cucumber's flame widget, which shows the same over the flame. Shows nothing with no fuel left, like MA's
 * own screens. Draws nothing, and lets clicks through to the slot under it.
 */
public final class FuelTooltipWidget extends AbstractWidget {
    private final @Nullable Slot fuel;
    private final IntSupplier fuelLeft;

    public FuelTooltipWidget(int x, int y, int size, @Nullable Slot fuel, IntSupplier fuelLeft) {
        super(x, y, size, size, Component.literal("Fuel"));
        this.fuel = fuel;
        this.fuelLeft = fuelLeft;
        this.active = false;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTicks) {
        if (!this.isHovered() || (this.fuel != null && this.fuel.hasItem()))
            return;

        var left = this.fuelLeft.getAsInt();
        if (left > 0)
            gfx.setTooltipForNextFrame(Minecraft.getInstance().font, Formatting.energy(left), mouseX, mouseY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { }
}
