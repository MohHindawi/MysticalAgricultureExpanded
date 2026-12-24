package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.iface.IToggleableSlot;
import com.blakebr0.mysticalagriculture.MysticalAgriculture;
import com.blakebr0.mysticalagriculture.container.slot.AugmentSlot;
import com.blakebr0.mysticalagriculture.container.slot.ElementSlot;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

/**
 * Paints over parts of MA's Tinkering Table screen with a blank part of its own texture. With
 * {@code TinkeringTable.hideUnusableSlots}, the padlocked slots, so only the slots the item in the table can use show.
 * With {@code labelSlots}, both arrows, as the slots are named instead (see {@link TinkeringTableLabels}); without it,
 * an arrow goes once no slot on its side shows: the left one points from the elemental essence slots, the right one
 * from the augment slots.
 */
public final class TinkeringTableCovers {
    public static final Identifier TEXTURE = MysticalAgriculture.resource("textures/gui/tinkering_table.png");

    /** A slot's frame, around the 16 by 16 item, from one pixel above and left of it. */
    static final int FRAME = 18;
    /** Where the texture is blank, far enough to cover a slot's frame or an arrow. */
    static final int BLANK_U = 60;
    static final int BLANK_V = 15;
    static final Area LEFT_ARROW = new Area(44, 49, 23, 15);
    static final Area RIGHT_ARROW = new Area(109, 49, 22, 15);

    private TinkeringTableCovers() { }

    /** A part of the screen, from its top left corner. */
    record Area(int x, int y, int width, int height) { }

    /** Covers what the options take off the screen, its top left at (left, top). */
    public static void extract(GuiGraphicsExtractor gfx, int left, int top, List<Slot> slots) {
        for (var area : covered(slots))
            gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + area.x(), top + area.y(), BLANK_U, BLANK_V, area.width(), area.height(), 256, 256);
    }

    /** The parts of the screen to cover: each locked slot's frame, and the arrows that are no longer wanted. */
    static List<Area> covered(List<Slot> slots) {
        boolean hides = ModConfigs.tinkeringTableHidesUnusableSlots();
        boolean labels = ModConfigs.tinkeringTableLabelsSlots();
        var areas = new ArrayList<Area>();
        boolean essenceShows = false;
        boolean augmentShows = false;
        for (var slot : slots) {
            if (!(slot instanceof IToggleableSlot))
                continue;

            boolean shows = slot.isActive() || !hides;
            if (!shows)
                areas.add(new Area(slot.x - 1, slot.y - 1, FRAME, FRAME));
            else if (slot instanceof ElementSlot)
                essenceShows = true;
            else if (slot instanceof AugmentSlot)
                augmentShows = true;
        }

        if (labels || !essenceShows)
            areas.add(LEFT_ARROW);
        if (labels || !augmentShows)
            areas.add(RIGHT_ARROW);
        return areas;
    }
}
