package com.mysticalagricultureexpanded.lib;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.augment.AttackAOEAugment;
import com.blakebr0.mysticalagriculture.augment.SpeedAugment;

import java.util.Set;

/**
 * The kind of an augment: Mystical Agriculture's augments of one kind are the same augment at different tiers, like
 * Mining AOE I to IV. MA lets one equipment piece take two of a kind, but for most kinds only one of them does
 * anything: the largest area, the highest Health Boost or effect level, the Strength in the first slot (both use one
 * attribute modifier id), one shared Absorption timer. Two Speeds and two Attack AOEs do add up: each pushes the player
 * or hits around the target on its own. An augment from another mod is a kind of its own.
 *
 * @param key    what augments of this kind share
 * @param stacks whether two of this kind on one equipment piece both do something
 */
public record AugmentKind(Object key, boolean stacks) {
    private static final String MA_AUGMENTS = "com.blakebr0.mysticalagriculture.augment";
    private static final Set<Class<?>> STACKING = Set.of(SpeedAugment.class, AttackAOEAugment.class);

    public static AugmentKind of(Augment augment) {
        var type = augment.getClass();
        if (!type.getPackageName().equals(MA_AUGMENTS))
            return new AugmentKind(augment.getId(), false);
        return new AugmentKind(type, STACKING.contains(type));
    }

    /** Whether an augment of this kind does something on an equipment piece that already has one of {@code other}. */
    public boolean goesWith(AugmentKind other) {
        return this.stacks || !this.key.equals(other.key);
    }
}
