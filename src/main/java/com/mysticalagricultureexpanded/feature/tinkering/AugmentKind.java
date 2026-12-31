package com.mysticalagricultureexpanded.feature.tinkering;

import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.augment.AbsorptionAugment;
import com.blakebr0.mysticalagriculture.augment.AttackAOEAugment;
import com.blakebr0.mysticalagriculture.augment.SpeedAugment;
import com.blakebr0.mysticalagriculture.augment.StrengthAugment;
import com.mysticalagricultureexpanded.config.ModConfigs;

import java.util.Set;

/**
 * The kind of an augment: Mystical Agriculture's augments of one kind are the same augment at different tiers, like
 * Mining AOE I to IV. MA lets one equipment piece take two of a kind, but for most kinds only one of them does
 * anything: the largest area, the highest Health Boost or effect level. Strength and Absorption go by slot in MA
 * (Strength's are one attribute modifier id, and only the first is added; Absorption's share one timer, which the
 * first one sets), but by level too with {@code AugmentStacking.highestWins} (see {@link HighestAugmentWins}). Two Speeds and two Attack AOEs do add up: each pushes the player or hits around
 * the target on its own. An augment from another mod is a kind of its own.
 *
 * @param key         what augments of this kind share
 * @param stacks      whether two of this kind on one equipment piece both do something
 * @param firstCounts whether, of two that don't stack, the earlier slot's is the one that counts, not the higher one
 */
public record AugmentKind(Object key, boolean stacks, boolean firstCounts) {
    private static final String MA_AUGMENTS = "com.blakebr0.mysticalagriculture.augment";
    private static final Set<Class<?>> STACKING = Set.of(SpeedAugment.class, AttackAOEAugment.class);
    private static final Set<Class<?>> FIRST_COUNTS = Set.of(StrengthAugment.class, AbsorptionAugment.class);

    public static AugmentKind of(Augment augment) {
        var type = augment.getClass();
        if (!type.getPackageName().equals(MA_AUGMENTS))
            return new AugmentKind(augment.getId(), false, false);
        return new AugmentKind(type, STACKING.contains(type), FIRST_COUNTS.contains(type) && !ModConfigs.highestAugmentWins());
    }

    /** Whether this is one of Mystical Agriculture's own kinds, whose behavior is known. */
    public boolean fromMysticalAgriculture() {
        return this.key instanceof Class<?>;
    }

    /** Whether an augment of this kind does something on an equipment piece that already has one of {@code other}. */
    public boolean goesWith(AugmentKind other) {
        return this.stacks || !this.key.equals(other.key);
    }
}
