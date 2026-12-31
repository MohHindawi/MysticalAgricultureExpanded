package com.mysticalagricultureexpanded.feature.machine.workingarea;

import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScanSquareTest {
    private static final BlockPos MACHINE = new BlockPos(10, 64, -20);

    @Test
    void theSquareIsInFrontOfTheMachine() {
        var area = ScanSquare.of(MACHINE, Direction.NORTH, 1, -1);
        assertEquals(MACHINE.offset(-1, 0, -3), area.from());
        assertEquals(MACHINE.offset(1, 0, -1), area.to());
    }

    @Test
    void startsInTheNearRowOnTheLeft() {
        // Facing north, the row next to the machine first, from west to east
        assertEquals(MACHINE.offset(-1, 0, -1), next(Direction.NORTH, 1, -1));
        assertEquals(MACHINE.offset(0, 0, -1), next(Direction.NORTH, 1, 0));
        assertEquals(MACHINE.offset(-1, 0, -2), next(Direction.NORTH, 1, 2));
        assertEquals(MACHINE.offset(1, 0, -3), next(Direction.NORTH, 1, 7));
    }

    @Test
    void startsOverAfterTheLastBlock() {
        assertEquals(next(Direction.NORTH, 1, -1), next(Direction.NORTH, 1, 8));
        // A range that shrank since the last block (an upgrade taken out) starts over too
        assertEquals(next(Direction.NORTH, 1, -1), next(Direction.NORTH, 1, 40));
    }

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = { "NORTH", "SOUTH", "EAST", "WEST" })
    void goesThroughEveryBlockOfTheSquareOnce(Direction facing) {
        var range = 2;
        var area = ScanSquare.of(MACHINE, facing, range, -1);
        var seen = new HashSet<BlockPos>();
        for (int last = -1; last < 24; last++) {
            var pos = next(facing, range, last);
            assertTrue(inside(area, pos), () -> pos + " is outside " + area);
            assertTrue(seen.add(pos), () -> pos + " came up twice");
        }
        assertEquals(25, seen.size());
        // It starts in the row next to the machine, on the machine's right as seen from the front, like MA's Harvester
        assertEquals(MACHINE.relative(facing).relative(RelativeSide.RIGHT.toDirection(facing), range), next(facing, range, -1));
        assertEquals(MACHINE.relative(facing).relative(RelativeSide.RIGHT.toDirection(facing), range - 1), next(facing, range, 0));
    }

    private static BlockPos next(Direction facing, int range, int last) {
        return ScanSquare.of(MACHINE, facing, range, last).next().orElseThrow();
    }

    private static boolean inside(WorkingArea area, BlockPos pos) {
        return pos.getX() >= area.from().getX() && pos.getX() <= area.to().getX()
                && pos.getY() == MACHINE.getY()
                && pos.getZ() >= area.from().getZ() && pos.getZ() <= area.to().getZ();
    }
}
