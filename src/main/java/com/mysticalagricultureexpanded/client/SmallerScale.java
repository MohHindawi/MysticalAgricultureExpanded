package com.mysticalagricultureexpanded.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Part of a screen drawn as if the GUI scale were one step lower, from ({@code left}, {@code top}) on: at GUI scale 3
 * everything in it is two thirds of its size, at 4 three quarters. Each of its own pixels still covers a whole number of
 * the window's, so text and sprites stay sharp. At GUI scale 1 it's drawn as is.
 *
 * @param left   where it starts, in the screen's coordinates
 * @param top    where it starts, in the screen's coordinates
 * @param factor how much smaller its pixels are than the screen's
 */
record SmallerScale(int left, int top, float factor) {
    /** The factor at the current GUI scale. */
    static float currentFactor() {
        int guiScale = (int) Minecraft.getInstance().getWindow().getGuiScale();
        return guiScale > 1 ? (guiScale - 1) / (float) guiScale : 1F;
    }

    /** A length of the area in the screen's coordinates. */
    int size(int length) {
        return Math.round(length * this.factor);
    }

    /** An x of the area in the screen's coordinates. */
    int x(int x) {
        return this.left + this.size(x);
    }

    /** A y of the area in the screen's coordinates. */
    int y(int y) {
        return this.top + this.size(y);
    }

    /** Draws in the area's coordinates until {@link #pop}. */
    void push(GuiGraphicsExtractor gfx) {
        gfx.pose().pushMatrix();
        gfx.pose().translate(this.left, this.top);
        gfx.pose().scale(this.factor);
    }

    void pop(GuiGraphicsExtractor gfx) {
        gfx.pose().popMatrix();
    }
}
