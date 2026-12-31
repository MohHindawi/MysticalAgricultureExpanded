package com.mysticalagricultureexpanded.feature.tooltipfullstops;

import com.mysticalagricultureexpanded.feature.tooltipfullstops.client.TrailingFullStops;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** No full stops at the end of Mystical Agriculture's tooltip lines. Only does something on the client. */
public final class TooltipFullStopsFeature {
    private TooltipFullStopsFeature() { }

    public static void register(IEventBus modBus) {
        if (FMLEnvironment.getDist() == Dist.CLIENT)
            TrailingFullStops.register(NeoForge.EVENT_BUS);
    }
}
