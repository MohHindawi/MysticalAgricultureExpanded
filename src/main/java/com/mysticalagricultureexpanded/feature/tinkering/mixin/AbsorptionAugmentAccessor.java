package com.mysticalagricultureexpanded.feature.tinkering.mixin;

import com.blakebr0.mysticalagriculture.augment.AbsorptionAugment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The Absorption level an Absorption augment gives, which MA keeps private; for {@code HighestAugmentWins}. */
@Mixin(AbsorptionAugment.class)
public interface AbsorptionAugmentAccessor {
    @Accessor("amplifier")
    int mysticalagricultureexpanded$amplifier();
}
