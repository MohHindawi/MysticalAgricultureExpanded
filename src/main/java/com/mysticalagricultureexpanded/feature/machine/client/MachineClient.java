package com.mysticalagricultureexpanded.feature.machine.client;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** The machine changes' client side. Only called on the physical client. */
public final class MachineClient {
    private MachineClient() { }

    public static void register(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(new MachineTabEvents());
        NeoForge.EVENT_BUS.register(SidesPanel.class);
        NeoForge.EVENT_BUS.register(new WorkingAreaRenderer());
        UpgradeTooltips.register(NeoForge.EVENT_BUS);
    }
}
