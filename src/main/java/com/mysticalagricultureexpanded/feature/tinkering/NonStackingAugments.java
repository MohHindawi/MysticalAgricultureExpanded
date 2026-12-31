package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The augments on an equipment piece that do nothing, because another of their {@link AugmentKind kind} is on it too
 * and the two don't add up. Of each such kind one counts (see {@link AugmentKind}): the earlier slot's, for Strength
 * and Absorption unless {@code AugmentStacking.highestWins}; otherwise the highest tier, and of equal tiers the earlier
 * slot's. Every other one of the kind is found here.
 */
public final class NonStackingAugments {
    /** Why an augment does nothing. */
    public enum Reason {
        /** The other is the same augment. */
        SAME,
        /** The other is higher, and only one counts: the highest, or for some kinds the earlier slot's. */
        LOWER,
        /** This one is higher, but the other is in an earlier slot, and for its kind only the earlier slot's counts. */
        NOT_FIRST
    }

    /** An augment that does nothing: {@code counts} is the one of its kind that does, in augment slot {@code slot}. */
    public record Idle(Reason reason, Augment counts, int slot) { }

    private NonStackingAugments() { }

    /** The equipment's augments that do nothing, by their augment slot. */
    public static Map<Integer, Idle> find(ItemStack equipment) {
        if (!(equipment.getItem() instanceof ITinkerable tinkerable))
            return Map.of();

        var byKind = new LinkedHashMap<AugmentKind, List<Integer>>();
        for (int slot = 0; slot < tinkerable.getAugmentSlots(); slot++) {
            var augment = AugmentUtils.getAugment(equipment, slot);
            if (augment != null && !AugmentKind.of(augment).stacks())
                byKind.computeIfAbsent(AugmentKind.of(augment), kind -> new ArrayList<>()).add(slot);
        }

        var idle = new TreeMap<Integer, Idle>();
        byKind.forEach((kind, slots) -> {
            if (slots.size() < 2)
                return;
            int counting = kind.firstCounts() ? slots.getFirst() : highest(equipment, slots);
            var counts = AugmentUtils.getAugment(equipment, counting);
            for (int slot : slots) {
                if (slot != counting)
                    idle.put(slot, new Idle(reason(kind, counts, AugmentUtils.getAugment(equipment, slot)), counts, counting));
            }
        });
        return idle;
    }

    /** The slot of the highest tier, the earliest of equal ones. */
    private static int highest(ItemStack equipment, List<Integer> slots) {
        int best = slots.getFirst();
        for (int slot : slots) {
            if (AugmentUtils.getAugment(equipment, slot).getTier() > AugmentUtils.getAugment(equipment, best).getTier())
                best = slot;
        }
        return best;
    }

    private static Reason reason(AugmentKind kind, Augment counts, Augment idle) {
        if (counts == idle || counts.getId().equals(idle.getId()))
            return Reason.SAME;
        return kind.firstCounts() && idle.getTier() > counts.getTier() ? Reason.NOT_FIRST : Reason.LOWER;
    }
}
