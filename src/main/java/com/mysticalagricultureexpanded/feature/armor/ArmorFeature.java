package com.mysticalagricultureexpanded.feature.armor;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;

/** The detailed Awakened Supremium armor. It's all drawing, so it only does something on the client. */
public final class ArmorFeature {
    private ArmorFeature() { }

    public static void register(IEventBus modBus) {
        if (FMLEnvironment.getDist() == Dist.CLIENT)
            ArmorClient.register(modBus);
    }
}
