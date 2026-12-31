package com.mysticalagricultureexpanded.feature.wateringcan.client;

import com.mysticalagricultureexpanded.feature.wateringcan.WateringCanParticles;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

/** The watering can changes' client side: the filled model and the growth particle. Only called on the physical client. */
public final class WateringCanClient {
    private WateringCanClient() { }

    public static void register(IEventBus modBus) {
        modBus.addListener(WateringCanClient::onRegisterConditionalItemModelProperties);
        modBus.addListener(WateringCanClient::onRegisterParticleProviders);
    }

    private static void onRegisterConditionalItemModelProperties(RegisterConditionalItemModelPropertyEvent event) {
        event.register(WateringCanFilled.ID, WateringCanFilled.MAP_CODEC);
    }

    private static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(WateringCanParticles.GROWTH.get(), WateringCanGrowthParticle.Provider::new);
    }
}
