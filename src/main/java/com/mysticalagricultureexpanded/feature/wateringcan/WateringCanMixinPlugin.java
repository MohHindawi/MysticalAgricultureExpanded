package com.mysticalagricultureexpanded.feature.wateringcan;

import com.mysticalagricultureexpanded.config.FeatureMixinPlugin;
import com.mysticalagricultureexpanded.config.MixinGate;

import java.util.Map;

import static com.mysticalagricultureexpanded.config.ConfigSections.WATERING_CANS;
import static com.mysticalagricultureexpanded.config.MixinGate.path;

/** The gates of the watering can mixins. */
public final class WateringCanMixinPlugin extends FeatureMixinPlugin {
    private static final Map<String, MixinGate> GATES = Map.of(
            "BaseWateringCanItemMixin", MixinGate.when(path(WATERING_CANS, "enabled"))
                    .andAnyOf(path(WATERING_CANS, "emptyCanMessage"), path(WATERING_CANS, "growthParticles")),
            "EssenceWateringCanItemMixin", MixinGate.when(path(WATERING_CANS, "enabled"), path(WATERING_CANS, "emptyCanMessage")),
            "WateringCanSoundMixin", MixinGate.when(path(WATERING_CANS, "enabled"), path(WATERING_CANS, "softerSound"))
    );

    @Override
    protected Map<String, MixinGate> gates() {
        return GATES;
    }
}
