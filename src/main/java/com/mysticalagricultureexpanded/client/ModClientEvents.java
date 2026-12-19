package com.mysticalagricultureexpanded.client;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-only mod bus events. Only registered when running on the physical client, so client classes
 * (screens, renderers, tints) are safe to reference from here.
 */
public final class ModClientEvents {
    @SubscribeEvent
    public void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        // event.register(ModMenuTypes.EXAMPLE.get(), ExampleScreen::new);
    }
}
