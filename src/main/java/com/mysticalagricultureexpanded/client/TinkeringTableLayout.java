package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.MysticalAgriculture;
import com.blakebr0.mysticalagriculture.container.slot.AugmentSlot;
import com.blakebr0.mysticalagriculture.container.slot.ElementSlot;
import com.blakebr0.mysticalagriculture.container.slot.TinkerableSlot;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.mixin.SlotAccessor;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.List;

/**
 * With {@code TinkeringTable.rearrangeScreen}, lays out MA's Tinkering Table screen anew: the item on the left in its
 * big box, its augment slots side by side right of it at the top under an Augments heading, and the four elemental
 * essence slots in a row under them, headed "Essences (WIP)". The arrows go, and the title moves to the left. The
 * screen's middle is redrawn from parts of MA's own texture, padlocked frames and all, and MA then draws its plain slot
 * over each open one where the slot now is.
 */
public final class TinkeringTableLayout {
    public static final Identifier TEXTURE = MysticalAgriculture.resource("textures/gui/tinkering_table.png");

    static final int COLOR = 0xFF404040;
    /** Left edge of the labels, as of MA's "Inventory". */
    public static final int LABEL_X = 8;

    /** The 26 by 26 box round the item slot in MA's texture, and the item's place in it. */
    static final int BOX_U = 75;
    static final int BOX_V = 44;
    static final int BOX = 26;
    static final int BOX_INSET = 5;
    /** A padlocked slot frame in MA's texture: 18 by 18, from a pixel above and left of the item. */
    static final int FRAME_U = 19;
    static final int FRAME_V = 17;
    static final int FRAME = 18;
    /** A blank strip of MA's texture, under the title, used to paint over the screen's old middle. */
    static final int BLANK_U = 7;
    static final int BLANK_V = 4;
    static final int BLANK_HEIGHT = 13;
    /** The part of the screen that's redrawn: everything between the title and "Inventory". */
    static final int AREA_X = 7;
    static final int AREA_Y = 17;
    static final int AREA_WIDTH = 162;
    static final int AREA_HEIGHT = 84;

    /** Where the item slot and the first slot of each row go, as slot positions (the item's top left). */
    static final int ITEM_X = 12;
    static final int ITEM_Y = 49;
    static final int ROW_X = 42;
    static final int AUGMENT_Y = 37;
    static final int ESSENCE_Y = 71;
    /** From one slot of a row to the next. */
    static final int SPACING = 18;
    /** How far above a row's slots its heading is. */
    static final int HEADING_UP = 11;

    private TinkeringTableLayout() { }

    /** Moves the slots in this client's copy of the menu; the server doesn't use slot positions. */
    public static void arrange(AbstractContainerMenu menu) {
        if (!ModConfigs.tinkeringTableRearrangesScreen())
            return;

        int augment = 0;
        int essence = 0;
        for (var slot : menu.slots) {
            if (slot instanceof TinkerableSlot)
                move(slot, ITEM_X, ITEM_Y);
            else if (slot instanceof AugmentSlot)
                move(slot, ROW_X + SPACING * augment++, AUGMENT_Y);
            else if (slot instanceof ElementSlot)
                move(slot, ROW_X + SPACING * essence++, ESSENCE_Y);
        }
    }

    private static void move(Slot slot, int x, int y) {
        var accessor = (SlotAccessor) slot;
        accessor.mysticalagricultureexpanded$setX(x);
        accessor.mysticalagricultureexpanded$setY(y);
    }

    /**
     * Redraws the screen's middle, its top left at (left, top), before MA draws its plain slot over the open ones:
     * blank, then the item's box and a padlocked frame for each augment and essence slot.
     */
    public static void extractBackground(GuiGraphicsExtractor gfx, int left, int top, List<Slot> slots) {
        if (!ModConfigs.tinkeringTableRearrangesScreen())
            return;

        for (int y = 0; y < AREA_HEIGHT; y += BLANK_HEIGHT)
            blit(gfx, left + AREA_X, top + AREA_Y + y, BLANK_U, BLANK_V, AREA_WIDTH, Math.min(BLANK_HEIGHT, AREA_HEIGHT - y));
        for (var slot : slots) {
            if (slot instanceof TinkerableSlot)
                blit(gfx, left + slot.x - BOX_INSET, top + slot.y - BOX_INSET, BOX_U, BOX_V, BOX, BOX);
            else if (slot instanceof AugmentSlot || slot instanceof ElementSlot)
                blit(gfx, left + slot.x - 1, top + slot.y - 1, FRAME_U, FRAME_V, FRAME, FRAME);
        }
    }

    /** Draws the row headings, relative to the screen's top left as the screen's own labels are, each over its row's first slot as "Inventory" is over the inventory's. */
    public static void extractLabels(GuiGraphicsExtractor gfx, Font font) {
        if (!ModConfigs.tinkeringTableRearrangesScreen())
            return;

        gfx.text(font, Component.translatable("gui.mysticalagricultureexpanded.tinkering_table.augments"), ROW_X, AUGMENT_Y - HEADING_UP, COLOR, false);
        gfx.text(font, Component.translatable("gui.mysticalagricultureexpanded.tinkering_table.essences"), ROW_X, ESSENCE_Y - HEADING_UP, COLOR, false);
    }

    private static void blit(GuiGraphicsExtractor gfx, int x, int y, int u, int v, int width, int height) {
        gfx.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, u, v, width, height, 256, 256);
    }
}
