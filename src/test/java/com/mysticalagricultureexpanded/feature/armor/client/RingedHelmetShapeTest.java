package com.mysticalagricultureexpanded.feature.armor.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.corners;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.cubes;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.solids;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The reshaped helmet's model: the approved design's pieces, round the head and clear of it, its faces apart. */
class RingedHelmetShapeTest {
    /** Boxes in the approved design, and in the model, which draws the cheek guards' on both sides. */
    private static final int BOXES = 46, MODEL_BOXES = 50;
    /** The head and its hat layer, in the head's space (pixels, +y down, the face towards -z). */
    static final double[] HEAD = { -4, -8, -4, 4, 0, 4 }, HAT = { -4.5, -8.5, -4.5, 4.5, 0.5, 4.5 };

    @Test
    void theHelmetHasTheDesignsBoxes() {
        assertEquals(BOXES, RingedHelmetShape.get().boxes().size());
        assertEquals(MODEL_BOXES, RingedHelmetShape.get().helmet().allBoxes().size());
        assertEquals(MODEL_BOXES, cubes(helmet()).size());
    }

    @Test
    void theHatLayerStaysInsideTheHelmetAboveTheBrow() {
        // the helmet is solid boxes round the head, as MA's is, so no part of the hat pokes out through its walls
        var solids = solids(helmet(), 0, 0, 0);
        for (var point : surface(ArmorPieceGeometry.boxes(HAT)))
            if (point.y < RingedHelmetShape.BROW)
                assertTrue(solids.stream().anyMatch(solid -> solid.contains(point)), point + " of the hat shows");
    }

    @Test
    void noTwoFacesAreInOnePlaneToFlicker() {
        assertEquals(List.of(), ArmorPieceGeometry.flickering(helmet(), HEAD, HAT));
    }

    @Test
    void norWithTheHorns() {
        var mesh = new MeshDefinition();
        ArmorPieces.define(mesh.getRoot(), "helmet", RingedHelmetShape.get().helmet(), false);
        ArmorPieces.define(mesh.getRoot(), "right_horns", HelmetHornShape.get().right(), false);
        ArmorPieces.define(mesh.getRoot(), "left_horns", HelmetHornShape.get().right().mirrored(), true);
        assertEquals(List.of(), ArmorPieceGeometry.flickering(LayerDefinition.create(mesh, 128, 128).bakeRoot(), HEAD, HAT));
    }

    @Test
    void theHelmetStaysClearOfTheShoulderPlates() {
        // standing, as the armor's arms are posed by default: their pivots at x -5 and 5, y 2
        var plates = ShoulderPlates.createLayer().bakeRoot();
        var solids = new ArrayList<>(solids(plates.getChild(ShoulderPlates.RIGHT), -5, 2, 0));
        solids.addAll(solids(plates.getChild(ShoulderPlates.LEFT), 5, 2, 0));
        for (var point : surface(helmet()))
            for (var solid : solids)
                assertTrue(!solid.contains(point), point + " inside a shoulder plate");
    }

    @Test
    void theHelmetCoversTheHeadAboveTheFaceAndLeavesTheFaceOpen() {
        var corners = corners(helmet());
        double top = corners.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double bottom = corners.stream().mapToDouble(v -> v.y).max().orElseThrow();
        double side = corners.stream().mapToDouble(v -> v.x).max().orElseThrow();
        double front = corners.stream().mapToDouble(v -> v.z).min().orElseThrow();
        double back = corners.stream().mapToDouble(v -> v.z).max().orElseThrow();
        // MA's helmet spans x -5..5, y -9..1, z -5..5: a little bigger, its top stepped up a pixel, its neck guard to the jaw
        assertTrue(top < -10 && top > -10.75, "top " + top);
        assertTrue(bottom > 0 && bottom < 1, "bottom " + bottom);
        assertTrue(side > 5.2 && side < 5.6, "side " + side);
        assertTrue(front < -5.2 && front > -5.8, "front " + front);
        assertTrue(back > 5.2 && back < 6, "back " + back);
        // the eyes (y -4..-3, x -3..-1 and 1..3) and mouth show from the front, the nose guard between the eyes
        var solids = solids(helmet(), 0, 0, 0);
        for (float x : new float[] { -2.5F, -1.5F, 1.5F, 2.5F, -3.5F, 3.5F })
            for (float y : new float[] { -3.5F, -1.5F })
                for (float z = -6; z < -4.5F; z += 0.1F) {
                    var point = new Vector3f(x, y, z);
                    assertTrue(solids.stream().noneMatch(solid -> solid.contains(point)), point + " covers the face");
                }
        assertTrue(solids.stream().anyMatch(solid -> solid.contains(new Vector3f(0, -3.5F, -5.1F))), "the nose guard");
    }

    @Test
    void theHelmetIsTheSameOnBothSides() {
        var corners = corners(helmet());
        assertTrue(ArmorPieceGeometry.mirrors(corners, corners));
    }

    static ModelPart helmet() {
        return RingedHelmet.createLayer().bakeRoot().getChild(RingedHelmet.HELMET);
    }
}
