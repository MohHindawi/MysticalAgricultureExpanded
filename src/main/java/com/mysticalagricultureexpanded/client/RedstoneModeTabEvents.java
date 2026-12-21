package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.lib.redstone.ServerRedstoneSettings;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Adds the {@link RedstoneModeTab} to machine screens, and forgets the server's settings on leaving it. Game bus. */
public final class RedstoneModeTabEvents {
    @SubscribeEvent
    public void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen))
            return;

        var tab = RedstoneModeTab.forScreen(screen);

        if (tab != null)
            event.addListener(tab);
    }

    @SubscribeEvent
    public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ServerRedstoneSettings.clear();
    }
}
