package com.mysticalagricultureexpanded.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/**
 * A widget in a {@link SmallerScale} area: laid out and drawn in the area's coordinates, and taking up its smaller size
 * on the screen, so the mouse finds it where it's drawn.
 */
abstract class ScaledWidget extends AbstractWidget {
    private final SmallerScale scale;
    private final int localX;
    private final int localY;
    private final int localWidth;
    private final int localHeight;

    ScaledWidget(SmallerScale scale, int x, int y, int width, int height, Component message) {
        super(scale.x(x), scale.y(y), scale.x(x + width) - scale.x(x), scale.y(y + height) - scale.y(y), message);
        this.scale = scale;
        this.localX = x;
        this.localY = y;
        this.localWidth = width;
        this.localHeight = height;
    }

    @Override
    protected final void extractWidgetRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        this.scale.push(gfx);
        this.extractScaled(gfx, this.localX, this.localY, this.localWidth, this.localHeight);
        this.scale.pop(gfx);
        this.extractUnscaled(gfx, mouseX, mouseY);
    }

    /** Draws the widget at its place in the area's coordinates. */
    protected abstract void extractScaled(GuiGraphicsExtractor gfx, int x, int y, int width, int height);

    /** Anything drawn in the screen's coordinates after it, such as a tooltip at the mouse. */
    protected void extractUnscaled(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
    }
}
