package com.mysticalagricultureexpanded.feature.machine.sides;

import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RelativeSideTest {
    @ParameterizedTest
    @EnumSource(value = Direction.class, names = { "NORTH", "SOUTH", "EAST", "WEST" })
    void everySideLooksBackAtItself(Direction facing) {
        for (var side : RelativeSide.values())
            assertEquals(side, RelativeSide.of(side.toDirection(facing), facing), () -> side + " facing " + facing);
    }

    @Test
    void leftIsOnTheLeftSeenFromTheFront() {
        // Standing in front of a machine facing north, you look south: its left is on your left, to the east
        assertEquals(Direction.EAST, RelativeSide.LEFT.toDirection(Direction.NORTH));
        assertEquals(Direction.WEST, RelativeSide.RIGHT.toDirection(Direction.NORTH));
    }
}
