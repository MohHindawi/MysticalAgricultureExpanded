package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.corners;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.cubes;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.solids;
import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceGeometry.surface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The reshaped boots' model: the approved design's pieces, over the wearer's pants and the leggings' shins (the reshaped
 * ones' and MA's), the boots mirrored, and no faces in one plane on them nor with the rest of the set, the wearer or
 * MA's leggings on a standing wearer.
 */
class RingedBootsShapeTest {
    /** Boxes in the approved design, on each boot. */
    private static final int BOOT_BOXES = 20;
    /** The wearer, in the body's space: its torso and jacket, its arms and sleeves, its legs and pants. */
    private static final double[] TORSO = { -4, 0, -2, 4, 12, 2 }, JACKET = { -4.25, -0.25, -2.25, 4.25, 12.25, 2.25 },
            RIGHT_ARM = { -8, 0, -2, -4, 12, 2 }, RIGHT_SLEEVE = { -8.25, -0.25, -2.25, -3.75, 12.25, 2.25 },
            LEFT_ARM = { 4, 0, -2, 8, 12, 2 }, LEFT_SLEEVE = { 3.75, -0.25, -2.25, 8.25, 12.25, 2.25 },
            RIGHT_LEG = { -3.9, 12, -2, 0.1, 24, 2 }, RIGHT_PANTS = { -4.15, 11.75, -2.25, 0.35, 24.25, 2.25 },
            LEFT_LEG = { -0.1, 12, -2, 3.9, 24, 2 }, LEFT_PANTS = { -0.35, 11.75, -2.25, 4.15, 24.25, 2.25 };
    /** MA's leggings, in the body's space: their waist and legs, as the armor layer's leggings model draws them. */
    private static final double[] MA_WAIST = { -4.5, -0.5, -2.5, 4.5, 12.5, 2.5 },
            MA_RIGHT_LEG = { -4.3, 11.6, -2.4, 0.5, 24.4, 2.4 }, MA_LEFT_LEG = { -0.5, 11.6, -2.4, 4.3, 24.4, 2.4 };
    /** Below here, in a leg's space, the boots hold whatever is worn under them: under their cuff, and past the leggings' knee. */
    private static final double HELD_FROM = 6.35;
    /** The right leg's pants, and MA's leggings' right leg, in its leg's space, where the boots hold them. */
    private static final double[] PANTS = { -2.25, HELD_FROM, -2.25, 2.25, 12.25, 2.25 }, MA_LEG = { -2.4, HELD_FROM, -2.4, 2.4, 12.4, 2.4 };

    @Test
    void theBootsHaveTheDesignsBoxes() {
        var shape = RingedBootsShape.get();
        assertEquals(BOOT_BOXES, shape.boxes().size(), "the left boot is the right one mirrored");
        assertEquals(BOOT_BOXES, shape.rightBoot().allBoxes().size());
        assertEquals(BOOT_BOXES, cubes(part(RingedBoots.RIGHT_BOOT)).size());
        assertEquals(BOOT_BOXES, cubes(part(RingedBoots.LEFT_BOOT)).size());
    }

    @Test
    void thePantsAndEitherLeggingsShinsStayInsideTheBoots() {
        assertHeld(surface(ArmorPieceGeometry.boxes(PANTS)), "the pants");
        assertHeld(surface(ArmorPieceGeometry.boxes(MA_LEG)), "MA's leggings");
        var reshaped = surface(PlatedLeggings.createLayer().bakeRoot().getChild(PlatedLeggings.RIGHT_LEG));
        assertHeld(reshaped.stream().filter(point -> point.y > HELD_FROM).toList(), "the reshaped leggings");
    }

    @Test
    void noTwoFacesAreInOnePlaneToFlickerOnTheirOwn() {
        assertEquals(List.of(), flickering(Leggings.NONE));
    }

    @Test
    void norWithTheRestOfTheReshapedSet() {
        assertEquals(List.of(), flickering(Leggings.RESHAPED));
    }

    @Test
    void norWithMasLeggings() {
        assertEquals(List.of(), flickering(Leggings.MA));
    }

    @Test
    void theBootsReachFromUnderTheKneeToBelowTheFeetAndStopShortOfTheOtherBoot() {
        var boot = corners(part(RingedBoots.RIGHT_BOOT));
        double top = boot.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double sole = boot.stream().mapToDouble(v -> v.y).max().orElseThrow();
        double outside = boot.stream().mapToDouble(v -> v.x).min().orElseThrow();
        double inside = boot.stream().mapToDouble(v -> v.x).max().orElseThrow();
        double front = boot.stream().mapToDouble(v -> v.z).min().orElseThrow();
        double back = boot.stream().mapToDouble(v -> v.z).max().orElseThrow();
        // under the leggings' knee ring (leg y 4.3..6), down a little past the feet (y 12) as MA's do (12.9)
        assertEquals(RingedBootsShape.TOP, top, 1e-6);
        assertTrue(top > 6.0, "top " + top);
        assertTrue(sole > 12.5 && sole < 12.9, "sole " + sole);
        assertTrue(outside < -3.5 && outside > -3.8, "outside " + outside);
        // past the pants, and inside the other boot's walls, which start at the middle (x 1.9) and reach as far out
        assertTrue(inside > 2.25 && inside < -RingedBootsShape.OUT, "inside " + inside);
        assertTrue(front < -3.6 && front > -3.9, "toe " + front);
        assertTrue(back > 3.3 && back < 3.5, "heel " + back);
    }

    @Test
    void theLeftBootMirrorsTheRight() {
        assertTrue(ArmorPieceGeometry.mirrors(corners(part(RingedBoots.RIGHT_BOOT)), corners(part(RingedBoots.LEFT_BOOT))));
    }

    /** Every point is inside the right boot, or in the seam where its walls meet its strip, covered from both sides. */
    private static void assertHeld(List<Vector3f> points, String what) {
        var solids = solids(part(RingedBoots.RIGHT_BOOT), 0, 0, 0);
        for (var point : points) {
            boolean inside = covered(solids, point)
                    || covered(solids, new Vector3f(point).add(0.05F, 0, 0)) && covered(solids, new Vector3f(point).sub(0.05F, 0, 0));
            assertTrue(inside, what + " show at " + point);
        }
    }

    private static boolean covered(List<ArmorPieceGeometry.Solid> solids, Vector3f point) {
        return solids.stream().anyMatch(solid -> solid.contains(point));
    }

    private enum Leggings { NONE, RESHAPED, MA }

    /**
     * Faces in one plane on a standing wearer in the boots: on their own, with the rest of the reshaped set (its
     * leggings, which leave their waist out under its chestplate), or with MA's leggings.
     */
    private static List<String> flickering(Leggings leggings) {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        if (leggings == Leggings.RESHAPED) {
            // the helmet and horns on the head, the chestplate's body, and on each arm (its pivot at x -5 or 5, y 2) the shoulder plate and arm
            var chest = ChainmailChestplateShape.get();
            ArmorPieces.define(root, "helmet", RingedHelmetShape.get().helmet(), false);
            ArmorPieces.define(root, "right_horns", HelmetHornShape.get().right(), false);
            ArmorPieces.define(root, "left_horns", HelmetHornShape.get().right().mirrored(), true);
            ArmorPieces.define(root, "body", chest.body(), false);
            var arm = new Piece(-5, 2, 0, 0, 0, 0, List.of(), List.of(ShoulderPlateShape.get().right(), chest.rightArm()));
            ArmorPieces.define(root, "right_arm", arm, false);
            ArmorPieces.define(root, "left_arm", arm.mirrored(), true);
        }
        // each leg's boot, and the reshaped leggings' leg, on the leg, pivoting at x -1.9 or 1.9, y 12
        var onLeg = leggings == Leggings.RESHAPED ? List.of(RingedBootsShape.get().rightBoot(), PlatedLeggingsShape.get().rightLeg())
                : List.of(RingedBootsShape.get().rightBoot());
        var leg = new Piece(-1.9, 12, 0, 0, 0, 0, List.of(), onLeg);
        ArmorPieces.define(root, "right_leg", leg, false);
        ArmorPieces.define(root, "left_leg", leg.mirrored(), true);
        var pieces = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        var wearer = List.of(RingedHelmetShapeTest.HEAD, RingedHelmetShapeTest.HAT, TORSO, JACKET, RIGHT_ARM, RIGHT_SLEEVE, LEFT_ARM,
                LEFT_SLEEVE, RIGHT_LEG, RIGHT_PANTS, LEFT_LEG, LEFT_PANTS);
        if (leggings == Leggings.MA) {
            wearer = new java.util.ArrayList<>(wearer);
            wearer.addAll(List.of(MA_WAIST, MA_RIGHT_LEG, MA_LEFT_LEG));
        }
        return ArmorPieceGeometry.flickering(pieces, wearer.toArray(double[][]::new));
    }

    private static ModelPart part(String name) {
        return RingedBoots.createLayer().bakeRoot().getChild(name);
    }
}
