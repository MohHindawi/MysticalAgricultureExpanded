package com.mysticalagricultureexpanded.feature.armor;

import com.mysticalagricultureexpanded.config.FeatureMixinPlugin;
import com.mysticalagricultureexpanded.config.MixinGate;

import java.util.Map;

import static com.mysticalagricultureexpanded.config.ConfigSections.DETAILED_ARMOR;
import static com.mysticalagricultureexpanded.config.MixinGate.ALWAYS;
import static com.mysticalagricultureexpanded.config.MixinGate.path;

/** The gates of the detailed armor mixins. */
public final class ArmorMixinPlugin extends FeatureMixinPlugin {
    private static final Map<String, MixinGate> GATES = Map.of(
            "HumanoidArmorLayerAccessor", ALWAYS,
            "HumanoidArmorLayerMixin", MixinGate.when(path(DETAILED_ARMOR, "enabled"))
                    .andAnyOf(path(DETAILED_ARMOR, "awakenedSupremiumRingedHelmet"), path(DETAILED_ARMOR, "awakenedSupremiumChainmailChestplate"),
                            path(DETAILED_ARMOR, "awakenedSupremiumPlatedLeggings"), path(DETAILED_ARMOR, "awakenedSupremiumRingedBoots")),
            "LivingEntityRendererAccessor", ALWAYS
    );

    @Override
    protected Map<String, MixinGate> gates() {
        return GATES;
    }
}
