package com.mysticalagricultureexpanded.config;

import com.mojang.serialization.JsonOps;
import com.mysticalagricultureexpanded.feature.machine.redstone.RedstoneControl;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedstoneModeTest {
    @Test
    void whenEachModeWorks() {
        assertTrue(RedstoneMode.IGNORE.allowsWork(false));
        assertTrue(RedstoneMode.IGNORE.allowsWork(true));
        assertTrue(RedstoneMode.PAUSE_WHEN_POWERED.allowsWork(false));
        assertFalse(RedstoneMode.PAUSE_WHEN_POWERED.allowsWork(true));
        assertFalse(RedstoneMode.RUN_WHEN_POWERED.allowsWork(false));
        assertTrue(RedstoneMode.RUN_WHEN_POWERED.allowsWork(true));
        // Pulse decides by its charge instead
        assertFalse(RedstoneMode.PULSE.allowsWork(false));
        assertFalse(RedstoneMode.PULSE.allowsWork(true));
        assertFalse(RedstoneMode.OFF.allowsWork(false));
        assertFalse(RedstoneMode.OFF.allowsWork(true));
    }

    @ParameterizedTest
    @EnumSource(RedstoneMode.class)
    void onlyModesThatDependOnTheSignalReadIt(RedstoneMode mode) {
        var reads = mode.allowsWork(false) != mode.allowsWork(true);
        assertEquals(reads, mode.readsSignal());
        assertEquals(mode == RedstoneMode.PULSE, mode.countsPulses());
    }

    @Test
    void cyclesThroughEveryModeBothWays() {
        var mode = RedstoneMode.IGNORE;
        for (int i = 0; i < RedstoneMode.values().length; i++) {
            assertEquals(RedstoneMode.values()[(i + 1) % RedstoneMode.values().length], mode.next());
            assertEquals(mode, mode.next().previous());
            mode = mode.next();
        }
        assertEquals(RedstoneMode.OFF, RedstoneMode.IGNORE.previous());
    }

    @ParameterizedTest
    @EnumSource(RedstoneMode.class)
    void isSavedAndSent(RedstoneMode mode) {
        var saved = RedstoneMode.CODEC.encodeStart(JsonOps.INSTANCE, mode).getOrThrow();
        assertEquals(mode.getSerializedName(), saved.getAsString());
        assertEquals(mode, RedstoneMode.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());

        var buf = new FriendlyByteBuf(Unpooled.buffer());
        RedstoneMode.STREAM_CODEC.encode(buf, mode);
        assertEquals(mode, RedstoneMode.STREAM_CODEC.decode(buf));
    }

    @ParameterizedTest
    @EnumSource(RedstoneMode.class)
    void hasANameAndDescription(RedstoneMode mode) {
        var prefix = "redstone_mode.mysticalagricultureexpanded." + mode.getSerializedName();
        assertEquals(prefix, ((TranslatableContents) mode.displayName().getContents()).getKey());
        assertEquals(prefix + ".desc", ((TranslatableContents) mode.description().getContents()).getKey());
    }

    @Test
    void basicControlPausesEveryMachine() {
        assertEquals(RedstoneMode.PAUSE_WHEN_POWERED, RedstoneControl.BASIC.modeOf(null, false));
        assertEquals(RedstoneMode.PAUSE_WHEN_POWERED, RedstoneControl.BASIC.modeOf(null, true));
    }

    @Test
    void nativeControlPausesOnlyMachinesThatDidAlready() {
        assertEquals(RedstoneMode.PAUSE_WHEN_POWERED, RedstoneControl.NATIVE.modeOf(null, true));
        assertEquals(RedstoneMode.IGNORE, RedstoneControl.NATIVE.modeOf(null, false));
    }
}
