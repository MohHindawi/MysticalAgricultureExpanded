package com.mysticalagricultureexpanded.compat.jade;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.lib.RedstoneMachines;
import net.minecraft.resources.Identifier;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Jade integration: a "Disabled by redstone" line on machines a redstone signal is pausing. Only loaded by Jade. */
@WailaPlugin(MysticalAgricultureExpanded.MOD_ID)
public class ModJadePlugin implements IWailaPlugin {
    /** Shared by the server data and the tooltip line, so turning the line off in Jade also stops the data requests. */
    static final Identifier REDSTONE_DISABLED = MysticalAgricultureExpanded.resource("redstone_disabled");

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (var machine : RedstoneMachines.all()) {
            registration.registerBlockDataProvider(RedstoneDisabledDataProvider.INSTANCE, machine.tile());
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (var machine : RedstoneMachines.all()) {
            registration.registerBlockComponent(RedstoneDisabledComponentProvider.INSTANCE, machine.block());
        }
    }
}
