package com.mysticalagricultureexpanded.feature.machine;

import com.mysticalagricultureexpanded.config.RedstoneMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerMachineSettingsTest {
    @AfterEach
    void clear() {
        ServerMachineSettings.clear();
    }

    @Test
    void withoutAServerEverythingIsOff() {
        ServerMachineSettings.clear();
        assertFalse(ServerMachineSettings.hasFullRedstoneControl());
        assertEquals(RedstoneMode.PAUSE_WHEN_POWERED, ServerMachineSettings.defaultRedstoneMode());
        assertFalse(ServerMachineSettings.showsWorkingArea());
        assertFalse(ServerMachineSettings.hasSideConfiguration());
        assertFalse(ServerMachineSettings.hasAutoTransfer());
    }

    @Test
    void eachSettingIsKeptApart() {
        ServerMachineSettings.set(true, RedstoneMode.OFF, false, true, false);
        assertTrue(ServerMachineSettings.hasFullRedstoneControl());
        assertEquals(RedstoneMode.OFF, ServerMachineSettings.defaultRedstoneMode());
        assertFalse(ServerMachineSettings.showsWorkingArea());
        assertTrue(ServerMachineSettings.hasSideConfiguration());
        assertFalse(ServerMachineSettings.hasAutoTransfer());

        ServerMachineSettings.set(false, RedstoneMode.IGNORE, true, false, true);
        assertFalse(ServerMachineSettings.hasFullRedstoneControl());
        assertEquals(RedstoneMode.IGNORE, ServerMachineSettings.defaultRedstoneMode());
        assertTrue(ServerMachineSettings.showsWorkingArea());
        assertFalse(ServerMachineSettings.hasSideConfiguration());
        assertTrue(ServerMachineSettings.hasAutoTransfer());
    }
}
