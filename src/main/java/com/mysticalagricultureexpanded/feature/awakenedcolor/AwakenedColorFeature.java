package com.mysticalagricultureexpanded.feature.awakenedcolor;

import com.mysticalagricultureexpanded.feature.awakenedcolor.client.AwakenedSupremiumTooltips;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** Awakened Supremium's values in orange in tooltips. Only does something on the client. */
public final class AwakenedColorFeature {
    private AwakenedColorFeature() { }

    public static void register(IEventBus modBus) {
        if (FMLEnvironment.getDist() == Dist.CLIENT)
            AwakenedSupremiumTooltips.register(NeoForge.EVENT_BUS);
    }
}
