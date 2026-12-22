package com.mysticalagricultureexpanded.testing;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;

/**
 * Gives items their default components, which a running server does when it loads its data. Without them a unit test
 * can't make any {@code ItemStack} but the empty one.
 */
public final class TestItems {
    private static boolean bound;

    private TestItems() { }

    /** Binds the default components of every registered item. Safe to call more than once. */
    public static synchronized void bind() {
        if (bound)
            return;
        // The lookup has no tags, so tag-based components get empty sets, which NeoForge only rejects in a dev run.
        var checking = SharedConstants.IS_RUNNING_IN_IDE;
        SharedConstants.IS_RUNNING_IN_IDE = false;
        try {
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createLookup())
                .forEach(DataComponentInitializers.PendingComponents::apply);
        } finally {
            SharedConstants.IS_RUNNING_IN_IDE = checking;
        }
        bound = true;
    }
}
