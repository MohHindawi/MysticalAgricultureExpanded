package com.mysticalagricultureexpanded.feature.wateringcan;

import com.mysticalagricultureexpanded.feature.wateringcan.client.WateringCanClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;

/** The watering can changes. Most of them are mixins, in {@code mixin}. */
public final class WateringCanFeature {
    private WateringCanFeature() { }

    public static void register(IEventBus modBus) {
        WateringCanParticles.init();

        if (FMLEnvironment.getDist() == Dist.CLIENT)
            WateringCanClient.register(modBus);
    }
}
