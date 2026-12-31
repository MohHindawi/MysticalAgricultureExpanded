package com.mysticalagricultureexpanded.feature.machine;

import com.mysticalagricultureexpanded.feature.machine.client.MachineClient;
import com.mysticalagricultureexpanded.feature.machine.network.MachineNetwork;
import com.mysticalagricultureexpanded.feature.machine.network.MachineSettingsSync;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSideCapabilities;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaWatchers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** The machine changes: redstone control, sides, working areas, upgrades and the rearranged screens. */
public final class MachineFeature {
    private MachineFeature() { }

    public static void register(IEventBus modBus) {
        MachineAttachments.init();
        modBus.register(new MachineNetwork());
        modBus.register(new MachineSideCapabilities());
        NeoForge.EVENT_BUS.register(new MachineSettingsSync());
        NeoForge.EVENT_BUS.register(WorkingAreaWatchers.class);

        if (FMLEnvironment.getDist() == Dist.CLIENT)
            MachineClient.register(modBus);
    }
}
