package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTables;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** The tinkering changes' client side: the Augmenting Table's screen and renderers. Only called on the physical client. */
public final class TinkeringClient {
    private TinkeringClient() { }

    public static void register(IEventBus modBus) {
        modBus.addListener(TinkeringClient::onRegisterMenuScreens);
        modBus.addListener(TinkeringClient::onRegisterRenderers);
        modBus.addListener(TinkeringClient::onRegisterPictureInPictureRenderers);
        AugmentStackingTooltips.register(NeoForge.EVENT_BUS);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AugmentingTables.MENU.get(), AugmentingTableScreen::new);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AugmentingTables.BLOCK_ENTITY.get(), AugmentingTableRenderer::new);
    }

    private static void onRegisterPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(SpinningItemRenderState.class, SpinningItemRenderer::new);
        event.register(WornArmorRenderState.class, WornArmorRenderer::new);
    }
}
