package com.mysticalagricultureexpanded.feature.accelerator;

import net.neoforged.bus.api.IEventBus;

/** The growth accelerator changes and the Dense Growth Accelerators. Their mixins are in {@code mixin}. */
public final class AcceleratorFeature {
    private AcceleratorFeature() { }

    public static void register(IEventBus modBus) {
        AcceleratorBlocks.init();
    }
}
