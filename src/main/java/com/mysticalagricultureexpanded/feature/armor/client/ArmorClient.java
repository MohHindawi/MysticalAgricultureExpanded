package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.client.WornFraming;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The detailed armor's models and layers, and how the Augmenting Table frames it. Only called on the physical client. */
public final class ArmorClient {
    private ArmorClient() { }

    public static void register(IEventBus modBus) {
        modBus.addListener(ArmorClient::onRegisterLayerDefinitions);
        modBus.addListener(ArmorClient::onAddLayers);
        WornFraming.addFramer(DetailedArmorFraming.INSTANCE);
    }

    private static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ShoulderPlates.LAYER, ShoulderPlates::createLayer);
        event.registerLayerDefinition(HelmetHorns.LAYER, HelmetHorns::createLayer);
        event.registerLayerDefinition(RingedHelmet.LAYER, RingedHelmet::createLayer);
        event.registerLayerDefinition(ChainmailChestplate.LAYER, ChainmailChestplate::createLayer);
        event.registerLayerDefinition(PlatedLeggings.LAYER, PlatedLeggings::createLayer);
        event.registerLayerDefinition(RingedBoots.LAYER, RingedBoots::createLayer);
    }

    /** Only the layers of the detailed armor that's on: each draws nothing while its part is off. */
    private static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        if (ModConfigs.awakenedSupremiumShoulderPlates())
            ShoulderPlateLayer.addTo(event);
        if (ModConfigs.awakenedSupremiumRingedHelmet())
            RingedHelmetLayer.addTo(event);
        if (ModConfigs.awakenedSupremiumChainmailChestplate())
            ChainmailChestplateLayer.addTo(event);
        if (ModConfigs.awakenedSupremiumPlatedLeggings())
            PlatedLeggingsLayer.addTo(event);
        if (ModConfigs.awakenedSupremiumRingedBoots())
            RingedBootsLayer.addTo(event);
        if (ModConfigs.awakenedSupremiumHorns())
            HelmetHornLayer.addTo(event);
    }
}
