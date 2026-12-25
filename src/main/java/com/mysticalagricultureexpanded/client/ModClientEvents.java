package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.init.ModBlockEntities;
import com.mysticalagricultureexpanded.init.ModMenuTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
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
    public void onRegisterPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(SpinningItemRenderState.class, SpinningItemRenderer::new);
        event.register(WornArmorRenderState.class, WornArmorRenderer::new);
    }
}
