package com.mysticalagricultureexpanded.feature.armor.client;

import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.corners;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.cubes;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.inside;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The shoulder plates' model: the approved design's pieces, clear of the wearer and its armor, mirrored. */
class ShoulderPlateShapeTest {
    /** Boxes per shoulder in the approved design. */
    private static final int BOXES = 69;
    /**
     * What a plate must stay out of, in its arm's space (pixels, +y down, the arm's outside at -x): the armored arm, the
     * armored body, the head with its hat layer, and a helmet.
     */
    private static final double[][] WEARER = {
            { -4, -3, -3, 2, 11, 3 },
            { 0, -3, -3, 10, 11, 3 },
            { 0.5, -10.5, -4.5, 9.5, -1.5, 4.5 },
            { 0, -11, -5, 10, -1, 5 },
    };

    @Test
    void eachShoulderHasTheDesignsBoxes() {
        assertEquals(BOXES, ShoulderPlateShape.get().boxes().size());
        assertEquals(BOXES, ShoulderPlateShape.get().right().allBoxes().size());
        assertEquals(BOXES, cubes(plate(ShoulderPlates.RIGHT)).size());
        assertEquals(BOXES, cubes(plate(ShoulderPlates.LEFT)).size());
    }

    @Test
    void platesStayClearOfTheWearerAndItsArmor() {
        for (var point : surface(plate(ShoulderPlates.RIGHT)))
            for (var box : WEARER)
                assertTrue(!inside(point, box), point + " inside " + Arrays.toString(box));
    }

    @Test
    void noTwoFacesAreInOnePlaneToFlicker() {
        assertEquals(List.of(), ArmorPieceGeometry.flickering(plate(ShoulderPlates.RIGHT), WEARER));
    }

    @Test
    void platesSitOnTopOfTheShoulder() {
        var corners = corners(plate(ShoulderPlates.RIGHT));
        double top = corners.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double outside = corners.stream().mapToDouble(v -> v.x).min().orElseThrow();
        // above the armored arm's top (y -3) and out past its side (x -4), but not far
        assertTrue(top < -3 && top > -8, "top " + top);
        assertTrue(outside < -4 && outside > -7, "outside " + outside);
    }

    @Test
    void leftPlateMirrorsTheRight() {
        assertTrue(ArmorPieceGeometry.mirrors(corners(plate(ShoulderPlates.RIGHT)), corners(plate(ShoulderPlates.LEFT))));
    }

    private static ModelPart plate(String name) {
        return ShoulderPlates.createLayer().bakeRoot().getChild(name);
    }
}
