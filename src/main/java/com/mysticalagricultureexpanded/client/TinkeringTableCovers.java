package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.MysticalAgriculture;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * With {@code TinkeringTable.labelSlots}, paints over the two arrows of MA's Tinkering Table screen with a blank part
 * of its own texture, as the slots are named instead (see {@link TinkeringTableLabels}).
 */
public final class TinkeringTableCovers {
    public static final Identifier TEXTURE = MysticalAgriculture.resource("textures/gui/tinkering_table.png");

    /** Where the texture is blank, far enough to cover an arrow. */
    static final int BLANK_U = 60;
    static final int BLANK_V = 15;
    static final Area LEFT_ARROW = new Area(44, 49, 23, 15);
    static final Area RIGHT_ARROW = new Area(109, 49, 22, 15);

    private TinkeringTableCovers() { }

    /** A part of the screen, from its top left corner. */
    record Area(int x, int y, int width, int height) { }

    /** Covers what the options take off the screen, its top left at (left, top). */
    public static void extract(GuiGraphicsExtractor gfx, int left, int top) {
        for (var area : covered())
            gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + area.x(), top + area.y(), BLANK_U, BLANK_V, area.width(), area.height(), 256, 256);
    }

    /** The parts of the screen to cover: both arrows while the slots are named, else nothing. */
    static List<Area> covered() {
        return ModConfigs.tinkeringTableLabelsSlots() ? List.of(LEFT_ARROW, RIGHT_ARROW) : List.of();
    }
}
