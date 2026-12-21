package com.mysticalagricultureexpanded.compat.jade;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneMachines;
import net.minecraft.resources.Identifier;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** Jade integration: a machine's redstone mode, and why redstone is stopping it if it is. Only loaded by Jade. */
@WailaPlugin(MysticalAgricultureExpanded.MOD_ID)
public class ModJadePlugin implements IWailaPlugin {
    /** Shared by the server data and the tooltip line, so turning the line off in Jade also stops the data requests. */
    static final Identifier REDSTONE = MysticalAgricultureExpanded.resource("redstone");

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (var machine : RedstoneMachines.all()) {
            registration.registerBlockDataProvider(RedstoneDataProvider.INSTANCE, machine.tile());
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (var machine : RedstoneMachines.all()) {
            registration.registerBlockComponent(RedstoneComponentProvider.INSTANCE, machine.block());
        }
    }
}
