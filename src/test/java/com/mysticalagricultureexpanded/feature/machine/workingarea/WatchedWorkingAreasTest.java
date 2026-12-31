package com.mysticalagricultureexpanded.feature.machine.workingarea;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WatchedWorkingAreasTest {
    private static final BlockPos MACHINE = new BlockPos(1, 2, 3);
    private static final WorkingArea AREA = new WorkingArea(new BlockPos(0, 2, 0), new BlockPos(2, 2, 2), Optional.of(new BlockPos(1, 2, 1)));
    private static final WorkingArea MOVED = new WorkingArea(new BlockPos(0, 2, 0), new BlockPos(2, 2, 2), Optional.of(new BlockPos(2, 2, 1)));

    @AfterEach
    void clear() {
        WatchedWorkingAreas.clear();
    }

    @Test
    void anAreaShowsOnceTheServerSendsIt() {
        WatchedWorkingAreas.start(MACHINE.mutable());
        assertTrue(WatchedWorkingAreas.isWatching(MACHINE));
        assertEquals(Map.of(), shown());
        WatchedWorkingAreas.update(MACHINE, Optional.of(AREA));
        assertEquals(Map.of(MACHINE, AREA), shown());
        WatchedWorkingAreas.update(MACHINE, Optional.of(MOVED));
        assertEquals(Map.of(MACHINE, MOVED), shown());
    }

    @Test
    void startingAgainKeepsTheArea() {
        WatchedWorkingAreas.start(MACHINE);
        WatchedWorkingAreas.update(MACHINE, Optional.of(AREA));
        WatchedWorkingAreas.start(MACHINE);
        assertEquals(Map.of(MACHINE, AREA), shown());
    }

    @Test
    void areasOfMachinesNotWatchedAreIgnored() {
        WatchedWorkingAreas.update(MACHINE, Optional.of(AREA));
        assertFalse(WatchedWorkingAreas.isWatching(MACHINE));
        assertEquals(Map.of(), shown());
    }

    @Test
    void stoppingHidesIt() {
        WatchedWorkingAreas.start(MACHINE);
        WatchedWorkingAreas.update(MACHINE, Optional.of(AREA));
        WatchedWorkingAreas.stop(MACHINE);
        assertFalse(WatchedWorkingAreas.isWatching(MACHINE));
        WatchedWorkingAreas.update(MACHINE, Optional.of(AREA));
        assertEquals(Map.of(), shown());
    }

    @Test
    void theServerStoppingItHidesIt() {
        WatchedWorkingAreas.start(MACHINE);
        WatchedWorkingAreas.update(MACHINE, Optional.of(AREA));
        WatchedWorkingAreas.update(MACHINE, Optional.empty());
        assertFalse(WatchedWorkingAreas.isWatching(MACHINE));
    }

    @Test
    void clearingHidesEverything() {
        WatchedWorkingAreas.start(MACHINE);
        WatchedWorkingAreas.start(MACHINE.above());
        WatchedWorkingAreas.clear();
        assertFalse(WatchedWorkingAreas.isWatching(MACHINE));
        assertFalse(WatchedWorkingAreas.isWatching(MACHINE.above()));
    }

    private static Map<BlockPos, WorkingArea> shown() {
        var shown = new HashMap<BlockPos, WorkingArea>();
        WatchedWorkingAreas.forEach(shown::put);
        return shown;
    }
}
