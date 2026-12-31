package com.mysticalagricultureexpanded.feature.machine.redstone;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PulseStateTest {
    @Test
    void aSignalTurningOnCharges() {
        var state = PulseState.NONE.withSignal(true);
        assertTrue(state.charged());
        assertTrue(state.powered());
    }

    @Test
    void aSignalThatStaysOnDoesntChargeAgain() {
        var state = PulseState.NONE.withSignal(true).discharged().withSignal(true);
        assertFalse(state.charged());
        assertTrue(state.powered());
    }

    @Test
    void aSignalTurningOffKeepsTheCharge() {
        var state = PulseState.NONE.withSignal(true).withSignal(false);
        assertTrue(state.charged());
        assertFalse(state.powered());
    }

    @Test
    void noSignalNoCharge() {
        assertEquals(PulseState.NONE, PulseState.NONE.withSignal(false));
    }

    @Test
    void theNextPulseChargesAgain() {
        var state = PulseState.NONE.withSignal(true).discharged().withSignal(false).withSignal(true);
        assertTrue(state.charged());
    }

    @Test
    void dischargingKeepsTheSignal() {
        assertEquals(new PulseState(false, true), new PulseState(true, true).discharged());
        assertEquals(PulseState.NONE, new PulseState(true, false).discharged());
    }

    @Test
    void isSaved() {
        var state = new PulseState(true, false);
        var saved = PulseState.CODEC.codec().encodeStart(JsonOps.INSTANCE, state).getOrThrow();
        assertEquals(state, PulseState.CODEC.codec().parse(JsonOps.INSTANCE, saved).getOrThrow());
    }
}
