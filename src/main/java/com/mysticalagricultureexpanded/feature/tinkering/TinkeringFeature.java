package com.mysticalagricultureexpanded.feature.tinkering;

import com.mysticalagricultureexpanded.feature.tinkering.client.TinkeringClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** The Tinkering Table changes, the Augmenting Table and augment stacking. */
public final class TinkeringFeature {
    private TinkeringFeature() { }

    public static void register(IEventBus modBus) {
        AugmentingTables.init();
        HiddenTinkeringTable.register(modBus);
        HighestAugmentWins.register(NeoForge.EVENT_BUS);

        if (FMLEnvironment.getDist() == Dist.CLIENT)
            TinkeringClient.register(modBus);
    }
}
