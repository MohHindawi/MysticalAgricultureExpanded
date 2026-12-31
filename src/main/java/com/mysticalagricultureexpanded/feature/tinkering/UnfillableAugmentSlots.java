package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.ITinkerable;
import com.blakebr0.mysticalagriculture.api.util.AugmentUtils;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Which of an equipment piece's empty augment slots no augment can usefully fill, so the Augmenting Table can warn
 * about them instead of leaving the player to go through every augment. An augment fits if it's turned on and the
 * equipment takes it (its type and tier, as MA checks), and is useful if it's of a kind that goes with the augments
 * already on (see {@link AugmentKind}). The empty slots fill in order: with room for one more useful augment, the first
 * empty slot is fine and the ones after it can't be filled.
 */
public final class UnfillableAugmentSlots {
    /** Why a slot can't be filled. */
    public enum Reason {
        /** No augment that's turned on goes on this kind of equipment. */
        NO_AUGMENT,
        /** Augments go on this kind of equipment, but none at its tier. */
        TIER_TOO_LOW,
        /** All the augments that fit are of kinds that don't add up, and the earlier slots take one of each. */
        ONE_EACH,
        /** All the augments that fit are of the kinds of those already on, and those don't add up. */
        CLASHES
    }

    /**
     * Why a slot can't be filled. {@code augments} are, for {@link Reason#ONE_EACH}, those that fit, and for
     * {@link Reason#CLASHES}, those already on that the rest clash with. {@code lowestTier} is, for
     * {@link Reason#TIER_TOO_LOW}, the lowest tier of an augment for this kind of equipment. {@code turnedOff} is how
     * many augments would fit but are turned off.
     */
    public record Unfillable(Reason reason, List<Augment> augments, int lowestTier, int turnedOff) { }

    private UnfillableAugmentSlots() { }

    /** The equipment's empty augment slots that can't be filled, by their index, out of {@code augments}. */
    public static Map<Integer, Unfillable> find(ItemStack equipment, Collection<Augment> augments) {
        if (!(equipment.getItem() instanceof ITinkerable tinkerable))
            return Map.of();

        var on = new ArrayList<AugmentKind>();
        var onAugments = new ArrayList<Augment>();
        var empty = new ArrayList<Integer>();
        for (int slot = 0; slot < tinkerable.getAugmentSlots(); slot++) {
            var augment = AugmentUtils.getAugment(equipment, slot);
            if (augment == null) {
                empty.add(slot);
            } else {
                on.add(AugmentKind.of(augment));
                onAugments.add(augment);
            }
        }
        if (empty.isEmpty())
            return Map.of();

        var fits = augments.stream().filter(augment -> augment.isEnabled() && tinkerable.canApplyAugment(augment)).toList();
        int turnedOff = (int) augments.stream().filter(augment -> !augment.isEnabled() && tinkerable.canApplyAugment(augment)).count();
        var useful = fits.stream().map(AugmentKind::of).filter(kind -> on.stream().allMatch(kind::goesWith)).toList();
        long room = useful.stream().anyMatch(AugmentKind::stacks) ? Long.MAX_VALUE : useful.stream().distinct().count();
        if (room >= empty.size())
            return Map.of();

        var why = reason(tinkerable, augments, fits, onAugments, turnedOff);
        var unfillable = new TreeMap<Integer, Unfillable>();
        for (var slot : empty.subList((int) room, empty.size()))
            unfillable.put(slot, why);
        return unfillable;
    }

    private static Unfillable reason(ITinkerable tinkerable, Collection<Augment> augments, List<Augment> fits, List<Augment> on, int turnedOff) {
        if (fits.isEmpty()) {
            var forType = augments.stream().filter(Augment::isEnabled)
                    .filter(augment -> augment.getAugmentTypes().stream().anyMatch(tinkerable.getAugmentTypes()::contains)).toList();
            if (forType.isEmpty())
                return new Unfillable(Reason.NO_AUGMENT, List.of(), 0, turnedOff);
            int lowest = forType.stream().mapToInt(Augment::getTier).min().orElseThrow();
            return new Unfillable(Reason.TIER_TOO_LOW, List.of(), lowest, turnedOff);
        }

        var fitKinds = fits.stream().map(AugmentKind::of).toList();
        var clashing = on.stream().filter(augment -> fitKinds.stream().anyMatch(kind -> !kind.goesWith(AugmentKind.of(augment)))).toList();
        if (clashing.isEmpty())
            return new Unfillable(Reason.ONE_EACH, fits, 0, turnedOff);
        return new Unfillable(Reason.CLASHES, clashing, 0, turnedOff);
    }
}
