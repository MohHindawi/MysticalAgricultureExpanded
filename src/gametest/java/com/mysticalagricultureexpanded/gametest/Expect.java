package com.mysticalagricultureexpanded.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;

import java.util.Objects;

/** Checks for GameTests. Vanilla's {@code assertValueEqual} swaps the expected and actual values in its message. */
public final class Expect {
    private Expect() { }

    public static void equal(GameTestHelper helper, Object actual, Object expected, String what) {
        if (!Objects.equals(actual, expected))
            throw helper.assertionException(Component.literal(what + ": expected " + expected + ", got " + actual));
    }
}
