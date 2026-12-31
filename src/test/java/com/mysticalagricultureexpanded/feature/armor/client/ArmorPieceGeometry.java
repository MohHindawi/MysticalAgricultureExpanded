package com.mysticalagricultureexpanded.feature.armor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Where a baked armor piece's cubes end up, in pixels in its parent's space, for checking a shape. */
public final class ArmorPieceGeometry {
    /** Points this close to a box's face count as touching it, not inside. */
    static final double TOUCHING = 0.02;
    /**
     * Faces closer than this, in pixels, can't be told apart by the depth buffer a couple of chunks away, nor ones more
     * nearly parallel than this (the cosine of 0.8 degrees).
     */
    private static final float APART = 0.02F, PARALLEL = 0.9999F;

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
    public static List<Vector3f[]> faces(ModelPart part, float x, float y, float z) {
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

    public static List<Vector3f[]> faces(ModelPart part) {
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

    /** A cube's face where its part puts it: its corners, its outward normal, which cube it's on, and whether that's the wearer's. */
    private record Face(Vector3f[] corners, Vector3f normal, int cube, String name, boolean worn) { }

    /**
     * Where faces of different cubes of {@code pieces} and the {@code wearer}'s boxes (x0, y0, z0, x1, y1, z1) lie in
     * one plane, facing the same way, over the same patch, out where it can be seen: the game can't tell which is in
     * front, so they flicker. Each is described by its two cubes and a point. The wearer's boxes against each other
     * don't count.
     */
    static List<String> flickering(ModelPart pieces, double[]... wearer) {
        var worn = boxes(wearer);
        var faces = new ArrayList<Face>();
        int[] cube = { 0 };
        addFaces(pieces, false, faces, cube);
        addFaces(worn, true, faces, cube);
        var solids = new ArrayList<>(solids(pieces, 0, 0, 0));
        solids.addAll(solids(worn, 0, 0, 0));
        var found = new ArrayList<String>();
        for (int i = 0; i < faces.size(); i++)
            for (int j = i + 1; j < faces.size(); j++) {
                Face a = faces.get(i), b = faces.get(j);
                if (a.cube() == b.cube() || a.worn() && b.worn() || a.normal().dot(b.normal()) < PARALLEL
                        || Math.abs(new Vector3f(b.corners()[0]).sub(a.corners()[0]).dot(a.normal())) > APART)
                    continue;
                // sampled over each face in turn, so a thin overlap at the edge of a big face isn't stepped over
                var shared = sharedPoint(a, b, solids);
                if (shared == null)
                    shared = sharedPoint(b, a, solids);
                if (shared != null)
                    found.add(a.name() + " and " + b.name() + " at " + shared);
            }
        return found;
    }

    /** The faces of a part's cubes, every cube numbered. */
    private static void addFaces(ModelPart part, boolean worn, List<Face> faces, int[] cube) {
        part.visit(new PoseStack(), (pose, path, index, c) -> {
            var centre = pose.pose().transformPosition((c.minX + c.maxX) / 32, (c.minY + c.maxY) / 32, (c.minZ + c.maxZ) / 32,
                    new Vector3f()).mul(16);
            for (var polygon : c.polygons) {
                var corners = new Vector3f[polygon.vertices().length];
                for (int i = 0; i < corners.length; i++) {
                    var vertex = polygon.vertices()[i];
                    corners[i] = pose.pose().transformPosition(vertex.x() / 16, vertex.y() / 16, vertex.z() / 16, new Vector3f()).mul(16);
                }
                var normal = new Vector3f(corners[1]).sub(corners[0]).cross(new Vector3f(corners[3]).sub(corners[0])).normalize();
                if (normal.dot(new Vector3f(corners[0]).add(corners[2]).mul(0.5F).sub(centre)) < 0)
                    normal.negate();
                faces.add(new Face(corners, normal, cube[0], path + "#" + index, worn));
            }
            cube[0]++;
        });
    }

    /** A part made of these boxes, (x0, y0, z0, x1, y1, z1) each. */
    static ModelPart boxes(double[]... boxes) {
        var mesh = new MeshDefinition();
        var cubes = CubeListBuilder.create();
        for (var b : boxes)
            cubes.addBox((float) b[0], (float) b[1], (float) b[2], (float) (b[3] - b[0]), (float) (b[4] - b[1]), (float) (b[5] - b[2]));
        mesh.getRoot().addOrReplaceChild("wearer", cubes, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32).bakeRoot();
    }

    /** A point inside both faces, a little off a's face not inside any solid, or null for none. */
    private static Vector3f sharedPoint(Face a, Face b, List<Solid> solids) {
        for (int s = 1; s < 20; s++)
            for (int t = 1; t < 20; t++) {
                var p = point(a.corners(), s / 20F, t / 20F);
                if (!within(p, b))
                    continue;
                var off = new Vector3f(a.normal()).mul(0.05F).add(p);
                if (solids.stream().noneMatch(solid -> solid.contains(off)))
                    return p;
            }
        return null;
    }

    /** Whether a point in a face's plane is inside it, not on its edge. */
    private static boolean within(Vector3f p, Face face) {
        var c = face.corners();
        var u = new Vector3f(c[1]).sub(c[0]);
        var v = new Vector3f(c[3]).sub(c[0]);
        var d = new Vector3f(p).sub(c[0]);
        float s = d.dot(u) / u.lengthSquared(), t = d.dot(v) / v.lengthSquared();
        float eu = 0.01F / u.length(), ev = 0.01F / v.length();
        return s > eu && s < 1 - eu && t > ev && t < 1 - ev;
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
