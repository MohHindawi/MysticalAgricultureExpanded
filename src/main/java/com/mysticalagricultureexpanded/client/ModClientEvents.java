package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.init.ModBlockEntities;
import com.mysticalagricultureexpanded.init.ModMenuTypes;
import com.mysticalagricultureexpanded.init.ModParticleTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

/**
 * Client-only mod bus events. Only registered when running on the physical client, so client classes
 * (screens, renderers, tints) are safe to reference from here.
 */
public final class ModClientEvents {
    @SubscribeEvent
    public void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.AUGMENTING_TABLE.get(), AugmentingTableScreen::new);
    }

    @SubscribeEvent
    public void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.AUGMENTING_TABLE.get(), AugmentingTableRenderer::new);
    }

    @SubscribeEvent
    public void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ShoulderPlates.LAYER, ShoulderPlates::createLayer);
        event.registerLayerDefinition(HelmetHorns.LAYER, HelmetHorns::createLayer);
        event.registerLayerDefinition(RingedHelmet.LAYER, RingedHelmet::createLayer);
        event.registerLayerDefinition(ChainmailChestplate.LAYER, ChainmailChestplate::createLayer);
        event.registerLayerDefinition(PlatedLeggings.LAYER, PlatedLeggings::createLayer);
        event.registerLayerDefinition(RingedBoots.LAYER, RingedBoots::createLayer);
    }

    @SubscribeEvent
    public void onAddLayers(EntityRenderersEvent.AddLayers event) {
        ShoulderPlateLayer.addTo(event);
        RingedHelmetLayer.addTo(event);
        ChainmailChestplateLayer.addTo(event);
        PlatedLeggingsLayer.addTo(event);
        RingedBootsLayer.addTo(event);
        HelmetHornLayer.addTo(event);
    }

    @SubscribeEvent
    public void onRegisterPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(SpinningItemRenderState.class, SpinningItemRenderer::new);
        event.register(WornArmorRenderState.class, WornArmorRenderer::new);
    }

    @SubscribeEvent
    public void onRegisterConditionalItemModelProperties(RegisterConditionalItemModelPropertyEvent event) {
        event.register(WateringCanFilled.ID, WateringCanFilled.MAP_CODEC);
    }

    @SubscribeEvent
    public void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticleTypes.WATERING_CAN_GROWTH.get(), WateringCanGrowthParticle.Provider::new);
    }
}
