package com.mysticalagricultureexpanded.feature.tinkering.client;

import net.minecraft.core.Direction;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where the Augmenting Table lays its equipment and augments on its top, for each way it can face. */
class AugmentingTableTopTest {
    private static final double EPSILON = 1e-9;

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = { "NORTH", "SOUTH", "EAST", "WEST" })
    void everythingLiesOnTheGreenTopWithoutOverlapping(Direction facing) {
        var all = List.of(AugmentingTableTop.equipment(facing), AugmentingTableTop.augment(facing, 0), AugmentingTableTop.augment(facing, 1));
        for (var item : all) {
            double half = item.scale() / 2;
            assertTrue(item.x() - half >= AugmentingTableTop.GREEN_FROM - EPSILON && item.x() + half <= AugmentingTableTop.GREEN_TO + EPSILON, item + " off the green in x");
            assertTrue(item.z() - half >= AugmentingTableTop.GREEN_FROM - EPSILON && item.z() + half <= AugmentingTableTop.GREEN_TO + EPSILON, item + " off the green in z");
            assertTrue(item.y() > AugmentingTableTop.SURFACE_Y && item.y() < AugmentingTableTop.SURFACE_Y + 0.03, item + " not just above the top");
        }
        for (int i = 0; i < all.size(); i++)
            for (int j = i + 1; j < all.size(); j++)
                assertFalse(overlap(all.get(i), all.get(j)), all.get(i) + " overlaps " + all.get(j));
    }

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = { "NORTH", "SOUTH", "EAST", "WEST" })
    void theAugmentsAreOnThePlayersRightAndTheFirstIsFurtherAway(Direction facing) {
        // The player who placed the table faced its facing
        var right = facing.getClockWise();
        var equipment = AugmentingTableTop.equipment(facing);
        var first = AugmentingTableTop.augment(facing, 0);
        var second = AugmentingTableTop.augment(facing, 1);

        assertTrue(along(first, right) > along(equipment, right) && along(second, right) > along(equipment, right));
        assertEquals(along(first, right), along(second, right), EPSILON, "the augments are in a column");
        assertTrue(along(first, facing) > along(second, facing), "Augment I not further from the player than Augment II");
        assertTrue(equipment.scale() > first.scale(), "the equipment not bigger than an augment");
    }

    @ParameterizedTest
    @EnumSource(value = Direction.class, names = { "NORTH", "SOUTH", "EAST", "WEST" })
    void theItemsTopPointsAwayFromThePlayer(Direction facing) {
        // Lying flat, an item's top points south; turning it by yRotation must make it point the way the table faces
        double radians = Math.toRadians(AugmentingTableTop.equipment(facing).yRotation());
        double x = Math.sin(radians), z = Math.cos(radians);
        assertEquals(facing.getStepX(), x, 1e-6, "x of the item's top");
        assertEquals(facing.getStepZ(), z, 1e-6, "z of the item's top");
    }

    private static double along(AugmentingTableTop.Placement item, Direction direction) {
        return item.x() * direction.getStepX() + item.z() * direction.getStepZ();
    }

    private static boolean overlap(AugmentingTableTop.Placement a, AugmentingTableTop.Placement b) {
        double reach = (a.scale() + b.scale()) / 2;
        return Math.abs(a.x() - b.x()) < reach && Math.abs(a.z() - b.z()) < reach;
    }
}
