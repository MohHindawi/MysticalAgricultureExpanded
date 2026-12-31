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
 * The reshaped chestplate's model: the approved design's pieces, clear of the wearer, the arms mirrored, and no faces
 * in one plane on it nor with the rest of the set on a standing wearer.
 */
class ChainmailChestplateShapeTest {
    /** Boxes in the approved design: the body's, and each arm's. */
    private static final int BODY_BOXES = 72, ARM_BOXES = 58;
    /** The torso and its jacket layer, in the body's space; the right arm and its sleeve, in the arm's. */
    private static final double[] TORSO = { -4, 0, -2, 4, 12, 2 }, JACKET = { -4.25, -0.25, -2.25, 4.25, 12.25, 2.25 },
            ARM = { -3, -2, -2, 1, 10, 2 }, SLEEVE = { -3.25, -2.25, -2.25, 1.25, 10.25, 2.25 };

    @Test
    void theChestplateHasTheDesignsBoxes() {
        var shape = ChainmailChestplateShape.get();
        assertEquals(BODY_BOXES + ARM_BOXES, shape.boxes().size());
        assertEquals(BODY_BOXES, shape.body().allBoxes().size());
        assertEquals(ARM_BOXES, shape.rightArm().allBoxes().size());
        assertEquals(BODY_BOXES, cubes(part(ChainmailChestplate.BODY)).size());
        assertEquals(ARM_BOXES, cubes(part(ChainmailChestplate.RIGHT_ARM)).size());
        assertEquals(ARM_BOXES, cubes(part(ChainmailChestplate.LEFT_ARM)).size());
    }

    @Test
    void theJacketAndSleevesStayInsideTheChestplate() {
        // solid boxes round the torso and arms, as MA's are, so no part of the wearer's outer layer pokes out through them
        assertInside(ArmorPieceGeometry.boxes(JACKET), part(ChainmailChestplate.BODY));
        assertInside(ArmorPieceGeometry.boxes(SLEEVE), part(ChainmailChestplate.RIGHT_ARM));
    }

    @Test
    void noTwoFacesAreInOnePlaneToFlicker() {
        assertEquals(List.of(), ArmorPieceGeometry.flickering(part(ChainmailChestplate.BODY), TORSO, JACKET));
        assertEquals(List.of(), ArmorPieceGeometry.flickering(part(ChainmailChestplate.RIGHT_ARM), ARM, SLEEVE));
    }

    @Test
    void norWithTheRestOfTheSetOnAStandingWearer() {
        // the helmet and horns on the head, the body on the body, and on each arm (its pivot at x -5 or 5, y 2) the shoulder plate and arm
        var shape = ChainmailChestplateShape.get();
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        ArmorPieces.define(root, "helmet", RingedHelmetShape.get().helmet(), false);
        ArmorPieces.define(root, "right_horns", HelmetHornShape.get().right(), false);
        ArmorPieces.define(root, "left_horns", HelmetHornShape.get().right().mirrored(), true);
        ArmorPieces.define(root, "body", shape.body(), false);
        var right = new Piece(-5, 2, 0, 0, 0, 0, List.of(), List.of(ShoulderPlateShape.get().right(), shape.rightArm()));
        ArmorPieces.define(root, "right_arm", right, false);
        ArmorPieces.define(root, "left_arm", right.mirrored(), true);
        assertEquals(List.of(), ArmorPieceGeometry.flickering(LayerDefinition.create(mesh, 128, 128).bakeRoot(),
                RingedHelmetShapeTest.HEAD, RingedHelmetShapeTest.HAT, TORSO, JACKET,
                new double[] { -8, 0, -2, -4, 12, 2 }, new double[] { -8.25, -0.25, -2.25, -3.75, 12.25, 2.25 },
                new double[] { 4, 0, -2, 8, 12, 2 }, new double[] { 3.75, -0.25, -2.25, 8.25, 12.25, 2.25 }));
    }

    @Test
    void theMailCoversTheTorsoToBelowTheWaistAndTheArmsToTheWrists() {
        var body = corners(part(ChainmailChestplate.BODY));
        double top = body.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double hem = body.stream().mapToDouble(v -> v.y).max().orElseThrow();
        double side = body.stream().mapToDouble(v -> v.x).max().orElseThrow();
        double front = body.stream().mapToDouble(v -> v.z).min().orElseThrow();
        // MA's chestplate body spans x -5..5, y -1..13, z -3..3
        assertTrue(top < 0 && top > -1, "top " + top);
        assertTrue(hem > 13 && hem < 14, "hem " + hem);
        assertTrue(side > 5 && side < 5.3, "side " + side);
        assertTrue(front < -3.25 && front > -3.5, "front " + front);
        var arm = corners(part(ChainmailChestplate.RIGHT_ARM));
        double armTop = arm.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double cuff = arm.stream().mapToDouble(v -> v.y).max().orElseThrow();
        double outside = arm.stream().mapToDouble(v -> v.x).min().orElseThrow();
        // under the shoulder plates, down to the hand, out to the cuff's rolled edge
        assertTrue(armTop < -2 && armTop > -3, "arm top " + armTop);
        assertTrue(cuff > 10.5 && cuff < 11, "cuff " + cuff);
        assertTrue(outside < -4 && outside > -4.5, "outside " + outside);
    }

    @Test
    void theLeftArmMirrorsTheRightAndTheBodyIsTheSameOnBothSides() {
        assertTrue(ArmorPieceGeometry.mirrors(corners(part(ChainmailChestplate.RIGHT_ARM)), corners(part(ChainmailChestplate.LEFT_ARM))));
        var body = corners(part(ChainmailChestplate.BODY));
        assertTrue(ArmorPieceGeometry.mirrors(body, body));
    }

    private static void assertInside(ModelPart layer, ModelPart armor) {
        var solids = solids(armor, 0, 0, 0);
        for (var point : surface(layer))
            assertTrue(solids.stream().anyMatch(solid -> solid.contains(point)), point + " shows");
    }

    private static ModelPart part(String name) {
        return ChainmailChestplate.createLayer().bakeRoot().getChild(name);
    }
}
