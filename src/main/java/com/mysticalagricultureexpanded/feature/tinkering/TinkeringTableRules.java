package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.IElementalItem;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;

/**
 * Which items the slots of MA's Tinkering Table take, on top of MA's own checks (see {@code TinkeringTableSlotMixin}).
 * An item in the table has a use there if it takes elemental essence or has an augment slot.
 */
public final class TinkeringTableRules {
    private TinkeringTableRules() { }

    /** Whether the table has anything to put in this item: elemental essence or an augment. */
    public static boolean hasUses(Item item) {
        return item instanceof IElementalItem || item instanceof ITinkerable tinkerable && tinkerable.getAugmentSlots() > 0;
    }

    /** Whether the table's item slot takes this item, which MA has already checked is tinkerable. */
    public static boolean itemSlotTakes(Item item) {
        return !ModConfigs.tinkeringTableRejectsItemsWithoutSlots() || hasUses(item);
    }

    /**
     * Whether an elemental essence slot takes items. MA lets one take them while the item in the table doesn't use
     * essence and the slot is padlocked, out of sight; with {@code lockedSlotsTakeNoEssence} only while it's open.
     */
    public static boolean essenceSlotTakes(Slot slot) {
        return !ModConfigs.tinkeringTableLockedSlotsTakeNoEssence() || slot.isActive();
    }
}
