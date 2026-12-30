package com.mysticalagricultureexpanded.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Where a baked armor piece's cubes end up, in pixels in its parent's space, for checking a shape. */
final class ArmorPieceGeometry {
    /** Points this close to a box's face count as touching it, not inside. */
    static final double TOUCHING = 0.02;

    private ArmorPieceGeometry() { }

    /** A cube where its part puts it: a point is inside if it is once taken back into the cube's own space. */
    record Solid(Matrix4f toCube, ModelPart.Cube cube) {
        boolean contains(Vector3f point) {
            var p = this.toCube.transformPosition(new Vector3f(point).div(16), new Vector3f()).mul(16);
            return p.x > this.cube.minX + TOUCHING && p.x < this.cube.maxX - TOUCHING && p.y > this.cube.minY + TOUCHING
                    && p.y < this.cube.maxY - TOUCHING && p.z > this.cube.minZ + TOUCHING && p.z < this.cube.maxZ - TOUCHING;
        }
    }

    /** The faces of a part's cubes, placed at (x, y, z) pixels. */
    static List<Vector3f[]> faces(ModelPart part, float x, float y, float z) {
        var faces = new ArrayList<Vector3f[]>();
        part.visit(at(x, y, z), (pose, path, index, cube) -> {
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

    static List<Vector3f[]> faces(ModelPart part) {
        return faces(part, 0, 0, 0);
    }

    /** Points spread over each face, eleven by eleven. */
    static List<Vector3f> surface(ModelPart part) {
        var points = new ArrayList<Vector3f>();
        for (var face : faces(part))
            for (int a = 0; a <= 10; a++)
                for (int b = 0; b <= 10; b++)
                    points.add(point(face, a / 10f, b / 10f));
        return points;
    }

    /** The part's cubes as solids, the part placed at (x, y, z) pixels. */
    static List<Solid> solids(ModelPart part, float x, float y, float z) {
        var solids = new ArrayList<Solid>();
        part.visit(at(x, y, z), (pose, path, index, cube) -> solids.add(new Solid(new Matrix4f(pose.pose()).invert(), cube)));
        return solids;
    }

    static List<Vector3f> corners(ModelPart part) {
        var corners = new ArrayList<Vector3f>();
        for (var face : faces(part))
            for (var v : face)
                if (corners.stream().noneMatch(c -> c.distance(v) < 1e-4))
                    corners.add(v);
        return corners;
    }

    static List<ModelPart.Cube> cubes(ModelPart part) {
        var cubes = new ArrayList<ModelPart.Cube>();
        part.visit(new PoseStack(), (pose, path, index, cube) -> cubes.add(cube));
        return cubes;
    }

    /** Whether a point is inside a box {x0, y0, z0, x1, y1, z1}, not just touching it. */
    static boolean inside(Vector3f p, double[] box) {
        return p.x > box[0] + TOUCHING && p.x < box[3] - TOUCHING && p.y > box[1] + TOUCHING && p.y < box[4] - TOUCHING
                && p.z > box[2] + TOUCHING && p.z < box[5] - TOUCHING;
    }

    /** Whether every corner of {@code a} has a mirror image, across x = 0, among {@code b}'s. */
    static boolean mirrors(List<Vector3f> a, List<Vector3f> b) {
        return a.size() == b.size() && a.stream().allMatch(v -> b.stream().anyMatch(
                w -> Math.abs(w.x + v.x) < 1e-3 && Math.abs(w.y - v.y) < 1e-3 && Math.abs(w.z - v.z) < 1e-3));
    }

    /** A point on a quad face, {@code s} along its first edge and {@code t} along its last. */
    private static Vector3f point(Vector3f[] face, float s, float t) {
        var u = new Vector3f(face[1]).sub(face[0]);
        var v = new Vector3f(face[3]).sub(face[0]);
        return new Vector3f(face[0]).add(u.mul(s)).add(v.mul(t));
    }

    private static PoseStack at(float x, float y, float z) {
        var pose = new PoseStack();
        pose.translate(x / 16, y / 16, z / 16);
        return pose;
    }
}
