package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.feature.machine.ServerMachineSettings;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WatchedWorkingAreas;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * Adds the {@link MachineTabs} to machine screens, and forgets the server's settings and the working areas shown on
 * leaving it. Game bus.
 */
public final class MachineTabEvents {
    @SubscribeEvent
    public void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof AbstractContainerScreen<?> screen)
            MachineTabs.forScreen(screen).forEach(event::addListener);
    }

    @SubscribeEvent
    public void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ServerMachineSettings.clear();
        WatchedWorkingAreas.clear();
    }
}
