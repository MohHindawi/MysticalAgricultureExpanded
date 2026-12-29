package com.mysticalagricultureexpanded.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The shoulder plates' model: the approved design's pieces, clear of the wearer and its armor, mirrored, unwrapped without overlaps. */
class ShoulderPlateShapeTest {
    /** Boxes per shoulder in the approved design. */
    private static final int BOXES = 73;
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
    private static final double TOUCHING = 0.02;

    @Test
    void eachShoulderHasTheDesignsBoxes() {
        assertEquals(BOXES, ShoulderPlateShape.get().boxes().size());
        assertEquals(BOXES, ShoulderPlateShape.get().right().allBoxes().size());
        assertEquals(BOXES, cubes(ShoulderPlates.RIGHT).size());
        assertEquals(BOXES, cubes(ShoulderPlates.LEFT).size());
    }

    @Test
    void platesStayClearOfTheWearerAndItsArmor() {
        for (var face : faces(ShoulderPlates.RIGHT))
            for (int a = 0; a <= 10; a++)
                for (int b = 0; b <= 10; b++) {
                    var point = point(face, a / 10f, b / 10f);
                    for (var box : WEARER)
                        assertTrue(!inside(point, box), point + " inside " + java.util.Arrays.toString(box));
                }
    }

    @Test
    void platesSitOnTopOfTheShoulder() {
        var corners = corners(ShoulderPlates.RIGHT);
        double top = corners.stream().mapToDouble(v -> v.y).min().orElseThrow();
        double outside = corners.stream().mapToDouble(v -> v.x).min().orElseThrow();
        // above the armored arm's top (y -3) and out past its side (x -4), but not far
        assertTrue(top < -3 && top > -8, "top " + top);
        assertTrue(outside < -4 && outside > -7, "outside " + outside);
    }

    @Test
    void leftPlateMirrorsTheRight() {
        var right = corners(ShoulderPlates.RIGHT);
        var left = corners(ShoulderPlates.LEFT);
        assertEquals(right.size(), left.size());
        for (var v : right)
            assertTrue(left.stream().anyMatch(w -> Math.abs(w.x + v.x) < 1e-3 && Math.abs(w.y - v.y) < 1e-3 && Math.abs(w.z - v.z) < 1e-3),
                    "no mirror of " + v);
    }

    @Test
    void texturePatchesFitAndDontOverlap() {
        var shape = ShoulderPlateShape.get();
        var boxes = shape.boxes();
        for (int i = 0; i < boxes.size(); i++) {
            var a = boxes.get(i);
            assertTrue(a.u() >= 0 && a.u() + a.textureWidth() <= ShoulderPlateShape.TEXTURE_WIDTH, a.toString());
            assertTrue(a.v() >= 0 && a.v() + a.textureHeight() <= shape.textureHeight(), a.toString());
            for (int j = i + 1; j < boxes.size(); j++) {
                var b = boxes.get(j);
                boolean apart = a.u() + a.textureWidth() <= b.u() || b.u() + b.textureWidth() <= a.u()
                        || a.v() + a.textureHeight() <= b.v() || b.v() + b.textureHeight() <= a.v();
                assertTrue(apart, a + " overlaps " + b);
            }
        }
        assertEquals(Integer.highestOneBit(shape.textureHeight()), shape.textureHeight(), "a power of two");
    }

    private static boolean inside(Vector3f p, double[] box) {
        return p.x > box[0] + TOUCHING && p.x < box[3] - TOUCHING && p.y > box[1] + TOUCHING && p.y < box[4] - TOUCHING
                && p.z > box[2] + TOUCHING && p.z < box[5] - TOUCHING;
    }

    /** A point on a quad face, {@code s} along its first edge and {@code t} along its last. */
    private static Vector3f point(Vector3f[] face, float s, float t) {
        var u = new Vector3f(face[1]).sub(face[0]);
        var v = new Vector3f(face[3]).sub(face[0]);
        return new Vector3f(face[0]).add(u.mul(s)).add(v.mul(t));
    }

    /** The faces of a plate's cubes, in its arm's space in pixels. */
    private static List<Vector3f[]> faces(String plate) {
        var faces = new ArrayList<Vector3f[]>();
        plate(plate).visit(new PoseStack(), (pose, path, index, cube) -> {
            for (var polygon : cube.polygons) {
                var face = new Vector3f[polygon.vertices().length];
                for (int i = 0; i < face.length; i++) {
                    var vertex = polygon.vertices()[i];
                    face[i] = pose.pose().transformPosition(vertex.x() / 16, vertex.y() / 16, vertex.z() / 16, new Vector3f()).mul(16);
                }
                faces.add(face);
            }
        });
        return faces;
    }

    private static List<Vector3f> corners(String plate) {
        var corners = new ArrayList<Vector3f>();
        for (var face : faces(plate))
            for (var v : face)
                if (corners.stream().noneMatch(c -> c.distance(v) < 1e-4))
                    corners.add(v);
        return corners;
    }

    private static List<ModelPart.Cube> cubes(String plate) {
        var cubes = new ArrayList<ModelPart.Cube>();
        plate(plate).visit(new PoseStack(), (pose, path, index, cube) -> cubes.add(cube));
        return cubes;
    }

    private static ModelPart plate(String name) {
        return ShoulderPlates.createLayer().bakeRoot().getChild(name);
    }
}
