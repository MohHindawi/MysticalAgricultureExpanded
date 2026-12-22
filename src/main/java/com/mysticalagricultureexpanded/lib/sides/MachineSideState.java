package com.mysticalagricultureexpanded.lib.sides;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * What a machine with configured sides keeps while it's loaded: one item handler per side mode, so pipes and caches
 * get the same object back each time. Never saved.
 */
public final class MachineSideState {
    private final Map<SideMode, SideItemHandler> handlers = new EnumMap<>(SideMode.class);

    SideItemHandler handler(SideMode mode, Supplier<SideItemHandler> factory) {
        return this.handlers.computeIfAbsent(mode, _ -> factory.get());
    }
}
