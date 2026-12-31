package com.mysticalagricultureexpanded.feature.machine.client;

import org.jspecify.annotations.Nullable;
import net.minecraft.world.inventory.Slot;

/** A machine screen laid out by {@link MachineScreenLayout}, as its mixins see it. Implemented on Cucumber's screens. */
public interface RearrangedScreen {
    /** The screen's fuel slot, moved to the left column; {@code null} if the screen isn't rearranged or has none. */
    @Nullable Slot mysticalagricultureexpanded$fuelSlot();
}
