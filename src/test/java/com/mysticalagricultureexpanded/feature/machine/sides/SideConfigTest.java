package com.mysticalagricultureexpanded.feature.machine.sides;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SideConfigTest {
    private static final SideConfig CHANGED = SideConfig.DEFAULT.withMode(RelativeSide.TOP, SideMode.INPUT)
            .withMode(RelativeSide.BACK, SideMode.NONE).withAutoOutput(true);

    @Test
    void theDefaultHasEverySideOnDefault() {
        for (var side : RelativeSide.values())
            assertEquals(SideMode.DEFAULT, SideConfig.DEFAULT.mode(side));
        assertTrue(SideConfig.DEFAULT.isDefault());
        assertTrue(SideConfig.DEFAULT.allDefault());
        assertFalse(SideConfig.DEFAULT.autoInput());
        assertFalse(SideConfig.DEFAULT.autoOutput());
    }

    @Test
    void changesMakeACopy() {
        assertEquals(SideMode.INPUT, CHANGED.mode(RelativeSide.TOP));
        assertEquals(SideMode.NONE, CHANGED.mode(RelativeSide.BACK));
        assertEquals(SideMode.DEFAULT, CHANGED.mode(RelativeSide.FRONT));
        assertTrue(CHANGED.autoOutput());
        assertTrue(SideConfig.DEFAULT.isDefault());
    }

    @Test
    void autoTransferAloneIsNotDefault() {
        var config = SideConfig.DEFAULT.withAutoInput(true);
        assertTrue(config.allDefault());
        assertFalse(config.isDefault());
        assertNotEquals(SideConfig.DEFAULT.withAutoInput(true), SideConfig.DEFAULT.withAutoOutput(true));
        assertNotEquals(SideConfig.DEFAULT.withAutoInput(true).hashCode(), SideConfig.DEFAULT.withAutoOutput(true).hashCode());
    }

    @Test
    void equalConfigsAreEqual() {
        var same = SideConfig.DEFAULT.withAutoOutput(true).withMode(RelativeSide.BACK, SideMode.NONE).withMode(RelativeSide.TOP, SideMode.INPUT);
        assertEquals(CHANGED, same);
        assertEquals(CHANGED.hashCode(), same.hashCode());
        assertEquals(CHANGED.toString(), same.toString());
        assertNotEquals(CHANGED, CHANGED.withMode(RelativeSide.TOP, SideMode.OUTPUT));
        assertNotEquals(CHANGED, "not a config");
    }

    @Test
    void savesOnlyWhatChanged() {
        var saved = SideConfig.CODEC.codec().encodeStart(JsonOps.INSTANCE, CHANGED).getOrThrow().getAsJsonObject();
        assertEquals("{\"back\":\"none\",\"top\":\"input\"}", saved.get("sides").toString());
        assertEquals(CHANGED, SideConfig.CODEC.codec().parse(JsonOps.INSTANCE, saved).getOrThrow());
        assertEquals(SideConfig.DEFAULT, SideConfig.CODEC.codec().parse(JsonOps.INSTANCE, new JsonObject()).getOrThrow());
    }

    @Test
    void travelsOverTheNetwork() {
        var buf = Unpooled.buffer();
        SideConfig.STREAM_CODEC.encode(buf, CHANGED);
        assertEquals(CHANGED, SideConfig.STREAM_CODEC.decode(buf));
    }

    @Test
    void anUnknownModeFromTheNetworkIsDefault() {
        var buf = Unpooled.buffer();
        for (int i = 0; i < RelativeSide.values().length; i++)
            buf.writeByte(99);
        buf.writeBoolean(false).writeBoolean(false);
        assertEquals(SideConfig.DEFAULT, SideConfig.STREAM_CODEC.decode(buf));
    }

    @Test
    void modesTheMachineCantUseGoBackToDefault() {
        var noInputs = MachineSlots.builder(2).fuel(0).output(1).build();
        var config = CHANGED.withMode(RelativeSide.LEFT, SideMode.INPUT_OUTPUT).withMode(RelativeSide.RIGHT, SideMode.FUEL);
        var valid = config.validFor(noInputs);
        assertEquals(SideMode.DEFAULT, valid.mode(RelativeSide.TOP));
        assertEquals(SideMode.DEFAULT, valid.mode(RelativeSide.LEFT));
        assertEquals(SideMode.FUEL, valid.mode(RelativeSide.RIGHT));
        assertEquals(SideMode.NONE, valid.mode(RelativeSide.BACK));
        assertTrue(valid.autoOutput());
    }
}
