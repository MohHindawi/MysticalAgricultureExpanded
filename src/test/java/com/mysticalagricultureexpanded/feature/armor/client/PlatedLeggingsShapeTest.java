package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.corners;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.cubes;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.solids;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The reshaped leggings' model: the approved design's pieces, over the wearer's pants, the legs mirrored, and no faces
 * in one plane on them nor with the rest of the set, the wearer or MA's boots on a standing wearer.
 */
class PlatedLeggingsShapeTest {
    /** Boxes in the approved design: the waist's, and each leg's. */
    private static final int WAIST_BOXES = 5, LEG_BOXES = 28;
    /** The wearer, in the body's space: its torso and jacket, its arms and sleeves, its legs and pants. */
    private static final double[] TORSO = { -4, 0, -2, 4, 12, 2 }, JACKET = { -4.25, -0.25, -2.25, 4.25, 12.25, 2.25 },
            RIGHT_ARM = { -8, 0, -2, -4, 12, 2 }, RIGHT_SLEEVE = { -8.25, -0.25, -2.25, -3.75, 12.25, 2.25 },
            LEFT_ARM = { 4, 0, -2, 8, 12, 2 }, LEFT_SLEEVE = { 3.75, -0.25, -2.25, 8.25, 12.25, 2.25 },
            RIGHT_LEG = { -3.9, 12, -2, 0.1, 24, 2 }, RIGHT_PANTS = { -4.15, 11.75, -2.25, 0.35, 24.25, 2.25 },
            LEFT_LEG = { -0.1, 12, -2, 3.9, 24, 2 }, LEFT_PANTS = { -0.35, 11.75, -2.25, 4.15, 24.25, 2.25 };
    /** MA's boots, in the body's space, where their texture draws them: leg y 6 down, x and z ±2.9 round the leg. */
    private static final double[] RIGHT_BOOT = { -4.8, 18, -2.9, 1.0, 24.9, 2.9 }, LEFT_BOOT = { -1.0, 18, -2.9, 4.8, 24.9, 2.9 };
    /** The right leg's pants, in its leg's space, from under the jacket (leg y 0.25) to the leggings' hem, inside the boots. */
    private static final double[] PANTS_TO_HEM = { -2.25, 0.25, -2.25, 2.25, 10, 2.25 };

    @Test
    void theLeggingsHaveTheDesignsBoxes() {
        var shape = PlatedLeggingsShape.get();
        assertEquals(WAIST_BOXES + LEG_BOXES, shape.boxes().size());
        assertEquals(WAIST_BOXES, shape.waist().allBoxes().size());
        assertEquals(LEG_BOXES, shape.rightLeg().allBoxes().size());
        assertEquals(WAIST_BOXES, cubes(part(PlatedLeggings.WAIST)).size());
        assertEquals(LEG_BOXES, cubes(part(PlatedLeggings.RIGHT_LEG)).size());
        assertEquals(LEG_BOXES, cubes(part(PlatedLeggings.LEFT_LEG)).size());
    }

    @Test
    void thePantsStayInsideTheLeggingsDownToTheBoots() {
        // solid boxes round each leg, inside as well as out, so no part of the pants pokes out through them
        var solids = solids(part(PlatedLeggings.RIGHT_LEG), 0, 0, 0);
        for (var point : surface(ArmorPieceGeometry.boxes(PANTS_TO_HEM)))
            assertTrue(solids.stream().anyMatch(solid -> solid.contains(point)), point + " shows");
    }

    @Test
    void noTwoFacesAreInOnePlaneToFlickerOnTheirOwn() {
        assertEquals(List.of(), flickering(false));
    }

    @Test
    void norWithTheRestOfTheSetAndMasBootsOnAStandingWearer() {
        assertEquals(List.of(), flickering(true));
    }

    @Test
    void theLegsCoverTheThighsToInsideTheBootsAndTheWaistIsInsideMasChestplate() {
        var leg = corners(part(PlatedLeggings.RIGHT_LEG));
        double top = leg.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double hem = leg.stream().mapToDouble(v -> v.y).max().orElseThrow();
        double outside = leg.stream().mapToDouble(v -> v.x).min().orElseThrow();
        double inside = leg.stream().mapToDouble(v -> v.x).max().orElseThrow();
        double front = leg.stream().mapToDouble(v -> v.z).min().orElseThrow();
        // from the hip down past the boots' top (leg y 6) to above their soles, the inside short of the other leg's pants
        assertEquals(0, top, 1e-6);
        assertTrue(hem > 10 && hem < 10.5, "hem " + hem);
        assertTrue(outside < -3.4 && outside > -3.7, "outside " + outside);
        assertTrue(inside > 2.25 && inside < 2.5, "inside " + inside);
        assertTrue(front < -3.4 && front > -3.6, "front " + front);
        var waist = corners(part(PlatedLeggings.WAIST));
        // MA's chestplate body, and the game's, span x -5..5, y -1..13, z -3..3
        assertTrue(waist.stream().allMatch(v -> Math.abs(v.x) < 5 && v.y > 9 && v.y < 13 && Math.abs(v.z) < 3), "waist " + waist);
    }

    @Test
    void theLeftLegMirrorsTheRightAndTheWaistIsTheSameOnBothSides() {
        assertTrue(ArmorPieceGeometry.mirrors(corners(part(PlatedLeggings.RIGHT_LEG)), corners(part(PlatedLeggings.LEFT_LEG))));
        var waist = corners(part(PlatedLeggings.WAIST));
        assertTrue(ArmorPieceGeometry.mirrors(waist, waist));
    }

    /**
     * Faces in one plane on a standing wearer with MA's boots: with the rest of the reshaped set, which leaves the waist
     * out, or the leggings on their own with the waist.
     */
    private static List<String> flickering(boolean withSet) {
        var shape = PlatedLeggingsShape.get();
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        if (withSet) {
            // the helmet and horns on the head, the chestplate's body, and on each arm (its pivot at x -5 or 5, y 2) the shoulder plate and arm
            var chest = ChainmailChestplateShape.get();
            ArmorPieces.define(root, "helmet", RingedHelmetShape.get().helmet(), false);
            ArmorPieces.define(root, "right_horns", HelmetHornShape.get().right(), false);
            ArmorPieces.define(root, "left_horns", HelmetHornShape.get().right().mirrored(), true);
            ArmorPieces.define(root, "body", chest.body(), false);
            var arm = new Piece(-5, 2, 0, 0, 0, 0, List.of(), List.of(ShoulderPlateShape.get().right(), chest.rightArm()));
            ArmorPieces.define(root, "right_arm", arm, false);
            ArmorPieces.define(root, "left_arm", arm.mirrored(), true);
        } else
            ArmorPieces.define(root, "waist", shape.waist(), false);
        // each leg on its leg, pivoting at x -1.9 or 1.9, y 12
        var leg = new Piece(-1.9, 12, 0, 0, 0, 0, List.of(), List.of(shape.rightLeg()));
        ArmorPieces.define(root, "right_leg", leg, false);
        ArmorPieces.define(root, "left_leg", leg.mirrored(), true);
        return ArmorPieceGeometry.flickering(LayerDefinition.create(mesh, 128, 128).bakeRoot(),
                RingedHelmetShapeTest.HEAD, RingedHelmetShapeTest.HAT, TORSO, JACKET, RIGHT_ARM, RIGHT_SLEEVE, LEFT_ARM, LEFT_SLEEVE,
                RIGHT_LEG, RIGHT_PANTS, LEFT_LEG, LEFT_PANTS, RIGHT_BOOT, LEFT_BOOT);
    }

    private static ModelPart part(String name) {
        return PlatedLeggings.createLayer().bakeRoot().getChild(name);
    }
}
