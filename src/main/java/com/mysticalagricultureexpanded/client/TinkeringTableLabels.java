package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.container.slot.AugmentSlot;
import com.blakebr0.mysticalagriculture.container.slot.ElementSlot;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

import java.util.List;

/**
 * With {@code TinkeringTable.labelSlots}, names the side slots of MA's Tinkering Table screen: "Augments" over the
 * augment slots and I and II left of them, and Air, Earth, Water and Fire right of the elemental essence slots, in
 * the order MA adds them. A slot hidden by {@code hideUnusableSlots} has no name; a padlocked one's is grey.
 */
public final class TinkeringTableLabels {
    static final int COLOR = 0xFF404040;
    static final int LOCKED_COLOR = 0xFF8B8B8B;
    /** From a slot's item to its name: essence names right of the frame, numerals left of it. */
    static final int ESSENCE_GAP = 20;
    static final int NUMERAL_GAP = 5;
    static final int TEXT_DOWN = 4;
    /** How far above the first augment slot its heading is. */
    static final int HEADING_UP = 12;
    static final List<String> ESSENCES = List.of("air", "earth", "water", "fire");
    static final List<String> NUMERALS = List.of("1", "2");

    private TinkeringTableLabels() { }

    /** Draws the names, relative to the screen's top left as the screen's own labels are. */
    public static void extract(GuiGraphicsExtractor gfx, Font font, List<Slot> slots) {
        if (!ModConfigs.tinkeringTableLabelsSlots())
            return;

        boolean hides = ModConfigs.tinkeringTableHidesUnusableSlots();
        int essence = 0;
        int augment = 0;
        boolean headed = false;
        for (var slot : slots) {
            if (slot instanceof ElementSlot && essence < ESSENCES.size()) {
                var name = Component.translatable("gui.mysticalagricultureexpanded.tinkering_table." + ESSENCES.get(essence++));
                if (shows(slot, hides))
                    gfx.text(font, name, slot.x + ESSENCE_GAP, slot.y + TEXT_DOWN, colorOf(slot), false);
            } else if (slot instanceof AugmentSlot && augment < NUMERALS.size()) {
                var numeral = Component.translatable("gui.mysticalagricultureexpanded.tinkering_table.augment_" + NUMERALS.get(augment++));
                if (!shows(slot, hides))
                    continue;

                gfx.text(font, numeral, slot.x - NUMERAL_GAP - font.width(numeral), slot.y + TEXT_DOWN, colorOf(slot), false);
                if (!headed) {
                    var heading = Component.translatable("gui.mysticalagricultureexpanded.tinkering_table.augments");
                    gfx.text(font, heading, slot.x + 8 - font.width(heading) / 2, slot.y - HEADING_UP, COLOR, false);
                    headed = true;
                }
            }
        }
    }

    private static boolean shows(Slot slot, boolean hides) {
        return slot.isActive() || !hides;
    }

    private static int colorOf(Slot slot) {
        return slot.isActive() ? COLOR : LOCKED_COLOR;
    }
}
