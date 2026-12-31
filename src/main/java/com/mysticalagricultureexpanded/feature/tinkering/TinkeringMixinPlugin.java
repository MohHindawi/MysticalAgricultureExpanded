package com.mysticalagricultureexpanded.feature.tinkering;

import com.mysticalagricultureexpanded.config.FeatureMixinPlugin;
import com.mysticalagricultureexpanded.config.MixinGate;

import java.util.Map;

import static com.mysticalagricultureexpanded.config.ConfigSections.AUGMENT_STACKING;
import static com.mysticalagricultureexpanded.config.ConfigSections.TINKERING_TABLE;
import static com.mysticalagricultureexpanded.config.MixinGate.ALWAYS;
import static com.mysticalagricultureexpanded.config.MixinGate.path;

/** The gates of the Tinkering Table and augment stacking mixins. */
public final class TinkeringMixinPlugin extends FeatureMixinPlugin {
    private static final Map<String, MixinGate> GATES = Map.of(
            "AbsorptionAugmentAccessor", ALWAYS,
            "AbsorptionAugmentMixin", MixinGate.when(path(AUGMENT_STACKING, "highestWins")),
            "TinkeringTableSlotMixin", MixinGate.when(path(TINKERING_TABLE, "enabled"))
                    .andAnyOf(path(TINKERING_TABLE, "rejectItemsWithoutSlots"), path(TINKERING_TABLE, "lockedSlotsTakeNoEssence")),
            "TinkeringTableScreenMixin", MixinGate.when(path(TINKERING_TABLE, "enabled"), path(TINKERING_TABLE, "rearrangeScreen"))
    );

    @Override
    protected Map<String, MixinGate> gates() {
        return GATES;
    }
}
