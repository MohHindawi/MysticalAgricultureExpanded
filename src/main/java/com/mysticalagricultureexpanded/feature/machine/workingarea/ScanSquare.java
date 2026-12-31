package com.mysticalagricultureexpanded.feature.machine.workingarea;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.Optional;

/**
 * The area of MA's Harvester and Mystical Automation's Fertilizer: a square of blocks level with the machine, in front
 * of it, that they go through one block per operation, row by row. Mirrors their {@code findNextPosition}.
 */
public final class ScanSquare {
    private ScanSquare() { }

    /**
     * @param machine       where the machine is
     * @param facing        the way its front faces
     * @param range         how far the square reaches from its centre
     * @param lastScanIndex the index of the block it checked last, -1 before the first
     */
    public static WorkingArea of(BlockPos machine, Direction facing, int range, int lastScanIndex) {
        var center = machine.relative(facing, range + 1);
        var size = range * 2 + 1;
        var index = lastScanIndex + 1 >= size * size ? 0 : lastScanIndex + 1;
        var x = index % size - range;
        var z = index / size - range;

        var next = switch (facing) {
            case NORTH -> center.offset(x, 0, -z);
            case SOUTH -> center.offset(-x, 0, z);
            case EAST -> center.offset(z, 0, x);
            case WEST -> center.offset(-z, 0, -x);
            default -> center;
        };

        return new WorkingArea(center.offset(-range, 0, -range), center.offset(range, 0, range), Optional.of(next));
    }
}
