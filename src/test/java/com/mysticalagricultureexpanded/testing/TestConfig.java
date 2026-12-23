package com.mysticalagricultureexpanded.testing;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Config values changed for one test. */
public final class TestConfig {
    private TestConfig() { }

    /** Runs {@code test} with a config value changed, then changes it back. */
    public static <T> void with(ModConfigSpec.ConfigValue<T> value, T changed, Runnable test) {
        var old = value.get();
        value.set(changed);
        try {
            test.run();
        } finally {
            value.set(old);
        }
    }
}
