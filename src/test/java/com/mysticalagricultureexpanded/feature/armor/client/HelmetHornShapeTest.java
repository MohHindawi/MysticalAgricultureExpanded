package com.mysticalagricultureexpanded.feature.armor.client;

import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.corners;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.cubes;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.inside;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.solids;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The helmet horns' model: the approved design's pieces, clear of the head and the shoulder plates, mirrored. */
class HelmetHornShapeTest {
    /** Boxes per side in the approved design: the big horn's and the small one's. */
    private static final int BOXES = 232;
    /** The head with its hat layer, in the head's space (pixels, +y down, the face towards -z), and the helmet on it. */
    private static final double[] HEAD = { -4.5, -8.5, -4.5, 4.5, 0.5, 4.5 }, HELMET = { -5, -9, -5, 5, 1, 5 };

    @Test
    void eachSideHasTheDesignsBoxes() {
        assertEquals(BOXES, HelmetHornShape.get().boxes().size());
        assertEquals(BOXES, HelmetHornShape.get().right().allBoxes().size());
        assertEquals(BOXES, cubes(side(HelmetHorns.RIGHT)).size());
        assertEquals(BOXES, cubes(side(HelmetHorns.LEFT)).size());
    }

    @Test
    void hornsStayClearOfTheHead() {
        for (var point : surface(horns()))
            assertTrue(!inside(point, HEAD), point + " inside " + Arrays.toString(HEAD));
    }

    @Test
    void noTwoFacesAreInOnePlaneToFlicker() {
        assertEquals(List.of(), ArmorPieceGeometry.flickering(horns(), HEAD, HELMET));
    }

    @Test
    void hornsStayClearOfTheShoulderPlates() {
        // standing, as the armor's arms are posed by default: their pivots at x -5 and 5, y 2
        var plates = ShoulderPlates.createLayer().bakeRoot();
        var solids = new ArrayList<>(solids(plates.getChild(ShoulderPlates.RIGHT), -5, 2, 0));
        solids.addAll(solids(plates.getChild(ShoulderPlates.LEFT), 5, 2, 0));
        for (var point : surface(horns()))
            for (var solid : solids)
                assertTrue(!solid.contains(point), point + " inside a shoulder plate");
    }

    @Test
    void hornsRiseFromTheTemplesUpAndBack() {
        var corners = corners(side(HelmetHorns.RIGHT));
        double top = corners.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double bottom = corners.stream().mapToDouble(v -> v.y).max().orElseThrow();
        double outside = corners.stream().mapToDouble(v -> v.x).min().orElseThrow();
        double inside = corners.stream().mapToDouble(v -> v.x).max().orElseThrow();
        double front = corners.stream().mapToDouble(v -> v.z).min().orElseThrow();
        double back = corners.stream().mapToDouble(v -> v.z).max().orElseThrow();
        // the helmet spans x -5..5, y -9..1, z -5..5: rooted on its side at the temple, rising five pixels above it,
        // no more than a pixel out from its side, sweeping back past it, and on the wearer's right
        assertTrue(bottom > -6 && bottom < -5, "bottom " + bottom);
        assertTrue(top < -13.5 && top > -15, "top " + top);
        assertTrue(outside < -5.5 && outside > -6, "outside " + outside);
        assertTrue(inside < 0, "inside " + inside);
        assertTrue(front > -5.5, "front " + front);
        assertTrue(back > 5.5 && back < 7, "back " + back);
    }

    @Test
    void theSmallHornsRootIsHiddenInTheBigHorn() {
        var small = HelmetHornShape.get().right().children().get(1).children().getFirst();
        var root = new Vector3f((float) small.x(), (float) small.y(), (float) small.z());
        var big = side(HelmetHorns.RIGHT).getChild("piece0");
        assertTrue(solids(big, 0, 0, 0).stream().anyMatch(solid -> solid.contains(root)), root + " shows");
        // and the small horn is lower than the big one, sweeping back under it
        var smallCorners = corners(side(HelmetHorns.RIGHT).getChild("piece1"));
        var bigCorners = corners(big);
        assertTrue(smallCorners.stream().mapToDouble(v -> v.y).min().orElseThrow() > bigCorners.stream().mapToDouble(v -> v.y).min().orElseThrow() + 2);
        assertTrue(smallCorners.stream().mapToDouble(v -> v.z).min().orElseThrow() > -3);
    }

    @Test
    void leftHornsMirrorTheRight() {
        assertTrue(ArmorPieceGeometry.mirrors(corners(side(HelmetHorns.RIGHT)), corners(side(HelmetHorns.LEFT))));
    }

    private static ModelPart horns() {
        return HelmetHorns.createLayer().bakeRoot().getChild(HelmetHorns.HORNS);
    }

    private static ModelPart side(String name) {
        return horns().getChild(name);
    }
}
