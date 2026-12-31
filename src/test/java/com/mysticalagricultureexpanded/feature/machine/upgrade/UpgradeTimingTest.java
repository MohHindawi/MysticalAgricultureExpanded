package com.mysticalagricultureexpanded.feature.machine.upgrade;

import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpgradeTimingTest {
    @Test
    void eachTickTakesItsTimeAndFuelEveryTick() {
        assertEquals(20, UpgradeTiming.EACH_TICK.ticks(20));
        assertEquals(200, UpgradeTiming.EACH_TICK.energy(20, 10));
        assertTrue(UpgradeTiming.EACH_TICK.usesFuelEachTick());
        assertFalse(UpgradeTiming.EACH_TICK.isPerStage());
    }

    @Test
    void anOperationTakesATickEvenWithNoTimeLeft() {
        // An Awakened Supremium upgrade brings short times down to 0
        assertEquals(1, UpgradeTiming.EACH_TICK.ticks(0));
        assertEquals(10, UpgradeTiming.EACH_TICK.energy(0, 10));
        assertEquals(1, UpgradeTiming.PER_OPERATION.ticks(0));
    }

    @Test
    void theFarmerCountsPerStage() {
        assertTrue(UpgradeTiming.EACH_TICK_PER_STAGE.isPerStage());
        assertEquals(20, UpgradeTiming.EACH_TICK_PER_STAGE.ticks(20));
        assertEquals(200, UpgradeTiming.EACH_TICK_PER_STAGE.energy(20, 10));
    }

    @Test
    void theInfuserFinishesOnAFreeTick() {
        assertEquals(21, UpgradeTiming.EACH_TICK_THEN_FINISH.ticks(20));
        assertEquals(200, UpgradeTiming.EACH_TICK_THEN_FINISH.energy(20, 10));
        assertEquals(1, UpgradeTiming.EACH_TICK_THEN_FINISH.ticks(0));
        assertEquals(0, UpgradeTiming.EACH_TICK_THEN_FINISH.energy(0, 10));
    }

    @Test
    void theHarvesterWaitsATickAndUsesFuelOnce() {
        assertEquals(21, UpgradeTiming.PER_OPERATION_AFTER_TIME.ticks(20));
        assertEquals(10, UpgradeTiming.PER_OPERATION_AFTER_TIME.energy(20, 10));
        assertFalse(UpgradeTiming.PER_OPERATION_AFTER_TIME.usesFuelEachTick());
    }

    @Test
    void theFertilizerUsesFuelOnce() {
        assertEquals(20, UpgradeTiming.PER_OPERATION.ticks(20));
        assertEquals(10, UpgradeTiming.PER_OPERATION.energy(20, 10));
    }

    @Test
    void energyDoesntOverflow() {
        assertEquals(4_000_000_000L, UpgradeTiming.EACH_TICK.energy(2_000_000, 2_000));
    }

    @Test
    void aProfileWithoutUpgradeUsesItsBaseStats() {
        var furnace = UpgradeProfile.of(UpgradeTiming.EACH_TICK, 200, 20, 40_000);
        assertEquals(200, furnace.ticks(null));
        assertEquals(20, furnace.fuelUsage(null));
        assertEquals(4_000, furnace.energy(null));
        assertEquals(40_000, furnace.fuelCapacity(null));
        assertFalse(furnace.usesArea());
        assertEquals(1, furnace.areaSide(null));
    }

    @Test
    void anUpgradeChangesEveryStat() {
        var furnace = UpgradeProfile.of(UpgradeTiming.EACH_TICK, 200, 20, 40_000);
        // 200 * 0.025, 20 * 48, 40,000 * 6
        assertEquals(5, furnace.ticks(MachineUpgradeTier.SUPREMIUM));
        assertEquals(960, furnace.fuelUsage(MachineUpgradeTier.SUPREMIUM));
        assertEquals(4_800, furnace.energy(MachineUpgradeTier.SUPREMIUM));
        assertEquals(240_000, furnace.fuelCapacity(MachineUpgradeTier.SUPREMIUM));
    }

    @Test
    void anUpgradeWidensTheWorkingArea() {
        var harvester = UpgradeProfile.withArea(UpgradeTiming.PER_OPERATION_AFTER_TIME, 100, 50, 80_000, 2);
        assertTrue(harvester.usesArea());
        assertEquals(5, harvester.areaSide(null));
        assertEquals(7, harvester.areaSide(MachineUpgradeTier.INFERIUM));
        assertEquals(17, harvester.areaSide(MachineUpgradeTier.AWAKENED_SUPREMIUM));
        // 100 * 0.833 is 83, and it waits a tick more; 100 * 0.005 is 0
        assertEquals(84, harvester.ticks(MachineUpgradeTier.INFERIUM));
        assertEquals(1, harvester.ticks(MachineUpgradeTier.AWAKENED_SUPREMIUM));
        assertEquals(100, harvester.energy(MachineUpgradeTier.INFERIUM));
    }
}
