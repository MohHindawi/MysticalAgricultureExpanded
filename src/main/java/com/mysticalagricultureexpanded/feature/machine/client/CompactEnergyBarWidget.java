package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.cucumber.Cucumber;
import com.blakebr0.cucumber.client.screen.widget.EnergyBarWidget;
import com.blakebr0.cucumber.util.Formatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.function.IntSupplier;

/**
 * Cucumber's energy bar cut down to a given height, for {@link MachineScreenLayout}: the empty bar's top rows and its
 * bottom edge, and the filled bar's bottom rows. Its tooltip is Cucumber's.
 */
public final class CompactEnergyBarWidget extends EnergyBarWidget {
    private static final Identifier TEXTURE = Cucumber.resource("textures/gui/widgets.png");
    private static final int TEXTURE_SIZE = 256;
    /** Cucumber's bar: 14 x 78, empty at u = 0, filled at u = 14. */
    private static final int FULL_HEIGHT = 78;
    private static final int FILLED_U = 14;

    private final IntSupplier energy;
    private final IntSupplier capacity;

    public CompactEnergyBarWidget(int x, int y, int height, IntSupplier energy, IntSupplier capacity) {
        super(x, y, energy, capacity);
        this.energy = energy;
        this.capacity = capacity;
        this.setHeight(height);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTicks) {
        int x = this.getX();
        int y = this.getY();
        int filled = this.filledRows();

        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.width, this.height - 1, TEXTURE_SIZE, TEXTURE_SIZE);
        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + this.height - 1, 0, FULL_HEIGHT - 1, this.width, 1, TEXTURE_SIZE, TEXTURE_SIZE);

        if (filled > 0)
            gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + this.height - filled, FILLED_U, FULL_HEIGHT - filled, this.width, filled, TEXTURE_SIZE, TEXTURE_SIZE);

        if (this.isHovered()) {
            var text = Formatting.number(this.energy.getAsInt()).append(" / ").append(Formatting.energy(this.capacity.getAsInt()));
            gfx.setTooltipForNextFrame(Minecraft.getInstance().font, text, mouseX, mouseY);
        }
    }

    /** Rows of the bar shown filled, leaving its top edge. Capped, since MA's machines can hold more than their capacity. */
    private int filledRows() {
        long energy = this.energy.getAsInt();
        long capacity = this.capacity.getAsInt();

        if (capacity <= 0)
            return 0;

        return (int) Math.min(this.height - 1, energy * this.height / capacity);
    }
}
