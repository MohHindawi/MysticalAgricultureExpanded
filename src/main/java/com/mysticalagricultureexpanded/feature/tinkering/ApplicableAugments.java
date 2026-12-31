package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The augments that can go in one of an equipment piece's augment slots, so the Augmenting Table can list them. An
 * augment fits if the equipment takes it, as MA checks (its type and tier), and is turned on. Of those, one works
 * there if it would do something next to the augments already on, as {@link NonStackingAugments} sees it with the
 * augment put in the slot: a higher Health Boost than the one on works, and the one on stops working; the same or a
 * lower one does nothing.
 */
public final class ApplicableAugments {
    /**
     * The augments that fit: {@code working} would do something in the slot, {@code idle} would do nothing, as one of
     * their kind on the equipment doesn't stack with them. {@code turnedOff} is how many more would fit but are turned
     * off. Each list is in the order of {@code augments}.
     */
    public record Applicable(List<Augment> working, List<Augment> idle, int turnedOff) {
        public static final Applicable NONE = new Applicable(List.of(), List.of(), 0);
    }

    private ApplicableAugments() { }

    /** The augments, out of {@code augments}, that fit in the equipment's augment slot {@code slot}. */
    public static Applicable find(ItemStack equipment, int slot, Collection<Augment> augments) {
        if (!(equipment.getItem() instanceof ITinkerable tinkerable) || slot < 0 || slot >= tinkerable.getAugmentSlots())
            return Applicable.NONE;

        var working = new ArrayList<Augment>();
        var idle = new ArrayList<Augment>();
        int turnedOff = 0;
        for (var augment : augments) {
            if (!tinkerable.canApplyAugment(augment))
                continue;
            if (!augment.isEnabled()) {
                turnedOff++;
                continue;
            }
            var with = equipment.copy();
            AugmentUtils.addAugment(with, augment, slot);
            (NonStackingAugments.find(with).containsKey(slot) ? idle : working).add(augment);
        }
        return new Applicable(List.copyOf(working), List.copyOf(idle), turnedOff);
    }
}
