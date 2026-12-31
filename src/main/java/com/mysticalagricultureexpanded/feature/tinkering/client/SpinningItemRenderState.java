package com.mysticalagricultureexpanded.feature.tinkering.client;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * An item drawn in 3D on a screen, turned {@code angle} degrees about its upright axis, filling the square from
 * ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}). Drawn by {@link SpinningItemRenderer}.
 */
public record SpinningItemRenderState(ItemStack stack, float angle, int x0, int y0, int x1, int y1,
        @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
    public SpinningItemRenderState(ItemStack stack, float angle, int x, int y, int size, @Nullable ScreenRectangle scissorArea) {
        this(stack, angle, x, y, x + size, y + size, scissorArea, PictureInPictureRenderState.getBounds(x, y, x + size, y + size, scissorArea));
    }

    /** One block (or one item's 16 pixels) is as wide as the square. */
    @Override
    public float scale() {
        return this.x1 - this.x0;
    }
}
