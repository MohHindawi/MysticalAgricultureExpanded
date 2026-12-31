package com.mysticalagricultureexpanded.feature.tinkering.client;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * An armor piece on a screen as it looks worn, in {@code slot}, turned {@code angle} degrees about its upright axis
 * and drawn {@code scale} pixels to the block, with the point {@code focus} blocks above the wearer's feet centred in
 * the box from ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}). Drawn by {@link WornArmorRenderer}.
 */
public record WornArmorRenderState(ItemStack stack, EquipmentSlot slot, float angle, float scale, float focus, int x0, int y0, int x1, int y1,
        @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
    public WornArmorRenderState(ItemStack stack, EquipmentSlot slot, float angle, float scale, float focus, ScreenRectangle box, @Nullable ScreenRectangle scissorArea) {
        this(stack, slot, angle, scale, focus, box.left(), box.top(), box.right(), box.bottom(), scissorArea,
                PictureInPictureRenderState.getBounds(box.left(), box.top(), box.right(), box.bottom(), scissorArea));
    }
}
