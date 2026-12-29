package com.mysticalagricultureexpanded.testing;

import com.blakebr0.mysticalagriculture.api.tinkering.IAugmentProvider;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.Item;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Blocks and items in 3D for the docs' pictures, drawn without a GPU: a block's JSON model, face by face, and an item
 * as the game makes it from its sprite, a pixel-thick slab with an edge round each pixel. Faces are shaded by the way
 * they face, as the game shades blocks, and drawn nearest pixel with a depth buffer, looking straight on (no
 * perspective), as the game draws items in its GUI.
 */
public final class DocModels {
    /** A textured quad in the scene's space: its corners and their texture coordinates, in texture pixels. */
    private record Quad(Vector3f[] corners, float[] u, float[] v, BufferedImage texture, boolean shaded) { }

    private final List<Quad> quads = new ArrayList<>();

    // --- building the scene --------------------------------------------------------------------------------------------

    /**
     * Adds a block's model, its coordinates (0 to 16) moved into the scene by {@code transform}. Follows the model's
     * parents for its elements and textures, and turns elements that have a rotation, as the game does.
     */
    public DocModels block(Identifier model, Matrix4fc transform) {
        var textures = new HashMap<String, String>();
        JsonArray elements = null;
        for (var id = model; id != null; ) {
            var json = json("assets/" + id.getNamespace() + "/models/" + id.getPath() + ".json");
            if (json.has("textures"))
                for (var texture : json.getAsJsonObject("textures").entrySet())
                    textures.putIfAbsent(texture.getKey(), texture.getValue().getAsString());
            if (elements == null && json.has("elements"))
                elements = json.getAsJsonArray("elements");
            id = json.has("parent") ? Identifier.parse(json.get("parent").getAsString()) : null;
        }
        if (elements == null)
            throw new IllegalArgumentException(model + " has no elements");
        for (var element : elements) {
            var box = element.getAsJsonObject();
            float[] from = floats(box, "from"), to = floats(box, "to");
            var placed = new Matrix4f(transform).mul(rotation(box));
            boolean shaded = !box.has("shade") || box.get("shade").getAsBoolean();
            for (var face : box.getAsJsonObject("faces").entrySet()) {
                var info = face.getValue().getAsJsonObject();
                float[] uv = floats(info, "uv");
                var texture = DocCanvas.texture(Identifier.parse(texture(textures, info.get("texture").getAsString())));
                this.face(face.getKey(), from, to, uv, texture, placed, shaded);
            }
        }
        return this;
    }

    /** A texture reference ({@code #name}, maybe through others) as the texture it names. */
    private static String texture(Map<String, String> textures, String reference) {
        for (int i = 0; reference.startsWith("#"); i++) {
            var next = textures.get(reference.substring(1));
            if (next == null || i > 16)
                throw new IllegalArgumentException("no texture for " + reference);
            reference = next;
        }
        return reference;
    }

    /**
     * An element's rotation, in model coordinates: by its angle round its axis through its origin and, with
     * {@code rescale}, stretched across the other two axes so the element still spans the block.
     */
    private static Matrix4f rotation(JsonObject box) {
        var turn = new Matrix4f();
        if (!box.has("rotation") || !box.get("rotation").isJsonObject())
            return turn;
        var rotation = box.getAsJsonObject("rotation");
        float[] origin = floats(rotation, "origin");
        float angle = (float) Math.toRadians(rotation.get("angle").getAsFloat());
        float stretch = rotation.has("rescale") && rotation.get("rescale").getAsBoolean() ? 1 / (float) Math.cos(angle) : 1;
        turn.translate(origin[0], origin[1], origin[2]);
        switch (rotation.get("axis").getAsString()) {
            case "x" -> turn.rotateX(angle).scale(1, stretch, stretch);
            case "y" -> turn.rotateY(angle).scale(stretch, 1, stretch);
            case "z" -> turn.rotateZ(angle).scale(stretch, stretch, 1);
            default -> throw new IllegalArgumentException("axis " + rotation.get("axis"));
        }
        return turn.translate(-origin[0], -origin[1], -origin[2]);
    }

    /**
     * Adds an item as the game makes one from its sprite: 16 by 16 by 1 in model coordinates (0 to 16), the sprite's
     * face towards +z, moved into the scene by {@code transform}.
     */
    public DocModels item(Item item, Matrix4fc transform) {
        var sprite = sprite(item);
        int size = sprite.getWidth();
        float px = 16F / size;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int color = sprite.getRGB(x, y);
                if (ARGB.alpha(color) == 0)
                    continue;
                var solid = solid(color);
                float[] from = { x * px, 16 - (y + 1) * px, 7.5F }, to = { (x + 1) * px, 16 - y * px, 8.5F }, whole = { 0, 0, 1, 1 };
                this.face("south", from, to, whole, solid, transform, true);
                this.face("north", from, to, whole, solid, transform, true);
                if (!opaque(sprite, x - 1, y))
                    this.face("west", from, to, whole, solid, transform, true);
                if (!opaque(sprite, x + 1, y))
                    this.face("east", from, to, whole, solid, transform, true);
                if (!opaque(sprite, x, y - 1))
                    this.face("up", from, to, whole, solid, transform, true);
                if (!opaque(sprite, x, y + 1))
                    this.face("down", from, to, whole, solid, transform, true);
            }
        }
        return this;
    }

    /**
     * Adds a baked entity model part and its children as the game draws them, each cube face by face: the model's
     * coordinates, in pixels, moved into the scene by {@code transform}, textured from {@code texture}, the size the
     * part was baked for.
     */
    public DocModels part(ModelPart part, Matrix4fc transform, BufferedImage texture) {
        part.visit(new PoseStack(), (pose, path, index, cube) -> {
            for (var polygon : cube.polygons) {
                var vertices = polygon.vertices();
                var points = new Vector3f[4];
                float[] u = new float[4], v = new float[4];
                for (int i = 0; i < 4; i++) {
                    var vertex = vertices[i];
                    var at = pose.pose().transformPosition(vertex.x() / 16, vertex.y() / 16, vertex.z() / 16, new Vector3f()).mul(16);
                    points[i] = transform.transformPosition(at);
                    u[i] = vertex.u() * texture.getWidth();
                    v[i] = vertex.v() * texture.getHeight();
                }
                var facing = transform.transformDirection(pose.transformNormal(polygon.normal(), new Vector3f()));
                var normal = new Vector3f(points[3]).sub(points[0]).cross(new Vector3f(points[1]).sub(points[0]));
                if (normal.lengthSquared() < 1e-12F)
                    continue;
                // render() takes a face's normal from its corners' winding: wind them the way the face faces
                if (normal.dot(facing) < 0) {
                    swap(points, 1, 3);
                    swap(u, 1, 3);
                    swap(v, 1, 3);
                }
                this.quads.add(new Quad(points, u, v, texture, true));
            }
        });
        return this;
    }

    private static void swap(Object[] values, int a, int b) {
        var value = values[a];
        values[a] = values[b];
        values[b] = value;
    }

    private static void swap(float[] values, int a, int b) {
        float value = values[a];
        values[a] = values[b];
        values[b] = value;
    }

    /** A face of a box from {@code from} to {@code to}, its corners matched to the uv rectangle as the game does. */
    private void face(String side, float[] f, float[] t, float[] uv, BufferedImage texture, Matrix4fc transform, boolean shaded) {
        float x0 = f[0], y0 = f[1], z0 = f[2], x1 = t[0], y1 = t[1], z1 = t[2];
        // corners in the order (u0, v0), (u1, v0), (u1, v1), (u0, v1), each seen from outside the box
        float[][] corners = switch (side) {
            case "up" -> new float[][] { { x0, y1, z0 }, { x1, y1, z0 }, { x1, y1, z1 }, { x0, y1, z1 } };
            case "down" -> new float[][] { { x0, y0, z1 }, { x1, y0, z1 }, { x1, y0, z0 }, { x0, y0, z0 } };
            case "north" -> new float[][] { { x1, y1, z0 }, { x0, y1, z0 }, { x0, y0, z0 }, { x1, y0, z0 } };
            case "south" -> new float[][] { { x0, y1, z1 }, { x1, y1, z1 }, { x1, y0, z1 }, { x0, y0, z1 } };
            case "west" -> new float[][] { { x0, y1, z0 }, { x0, y1, z1 }, { x0, y0, z1 }, { x0, y0, z0 } };
            case "east" -> new float[][] { { x1, y1, z1 }, { x1, y1, z0 }, { x1, y0, z0 }, { x1, y0, z1 } };
            default -> throw new IllegalArgumentException(side);
        };
        var points = new Vector3f[4];
        for (int i = 0; i < 4; i++)
            points[i] = transform.transformPosition(new Vector3f(corners[i]));
        float scaleU = texture.getWidth() / 16F, scaleV = texture.getHeight() / 16F;
        if (texture.getWidth() == 1)
            scaleU = scaleV = 1;
        this.quads.add(new Quad(points, new float[] { uv[0] * scaleU, uv[2] * scaleU, uv[2] * scaleU, uv[0] * scaleU },
                new float[] { uv[1] * scaleV, uv[1] * scaleV, uv[3] * scaleV, uv[3] * scaleV }, texture, shaded));
    }

    // --- drawing -------------------------------------------------------------------------------------------------------

    /**
     * Draws the scene into a picture {@code width} by {@code height} picture pixels: {@code view} turns the scene so
     * the viewer looks down -z with +y up, and a unit of the turned scene is {@code pixelsPerUnit} pixels, with its
     * origin at the picture's centre.
     */
    public BufferedImage render(int width, int height, Matrix4fc view, float pixelsPerUnit, Shading shading) {
        var picture = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        var depth = new float[width * height];
        java.util.Arrays.fill(depth, Float.NEGATIVE_INFINITY);
        for (var quad : this.quads) {
            var c = quad.corners();
            var normal = new Vector3f(c[3]).sub(c[0]).cross(new Vector3f(c[1]).sub(c[0])).normalize();
            float shade = quad.shaded() ? shading.shade(normal, view.transformDirection(new Vector3f(normal)).normalize()) : 1;
            var screen = new Vector3f[4];
            for (int i = 0; i < 4; i++) {
                var p = view.transformPosition(new Vector3f(c[i]));
                screen[i] = new Vector3f(width / 2F + p.x * pixelsPerUnit, height / 2F - p.y * pixelsPerUnit, p.z);
            }
            this.triangle(picture, depth, quad, screen, 0, 1, 2, shade);
            this.triangle(picture, depth, quad, screen, 0, 2, 3, shade);
        }
        return picture;
    }

    /** How faces are lit. */
    public enum Shading {
        /** As the game shades blocks in the world, by the way a face faces: full on top, half below, 0.8 and 0.6 on the sides. */
        WORLD,
        /** A block in the GUI, shaded as in the world but by the way its faces face before the GUI turns it. */
        GUI_BLOCK,
        /** An item turned in the GUI: brightest where it faces the viewer, the edges darker. */
        GUI_ITEM,
        /** An entity in the world, lit as the game lights one: by two lights from above, one in front and one behind. */
        ENTITY;

        private static final Vector3f LIGHT_0 = new Vector3f(0.2F, 1.0F, -0.7F).normalize();
        private static final Vector3f LIGHT_1 = new Vector3f(-0.2F, 1.0F, 0.7F).normalize();

        float shade(Vector3f scene, Vector3f view) {
            return switch (this) {
                case GUI_ITEM -> 0.6F + 0.4F * Math.abs(view.z);
                case ENTITY -> Math.min(1F, 0.4F + 0.6F * (Math.max(0, scene.dot(LIGHT_0)) + Math.max(0, scene.dot(LIGHT_1))));
                default -> block(scene);
            };
        }
    }

    static float block(Vector3f n) {
        return Math.min(1F, n.x * n.x * 0.6F + n.y * n.y * ((3F + n.y) / 4F) + n.z * n.z * 0.8F);
    }

    private void triangle(BufferedImage picture, float[] depth, Quad quad, Vector3f[] s, int ia, int ib, int ic, float shade) {
        var a = s[ia];
        var b = s[ib];
        var c = s[ic];
        float area = (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
        if (Math.abs(area) < 1e-6)
            return;
        int minX = Math.max(0, (int) Math.floor(Math.min(a.x, Math.min(b.x, c.x))));
        int maxX = Math.min(picture.getWidth() - 1, (int) Math.ceil(Math.max(a.x, Math.max(b.x, c.x))));
        int minY = Math.max(0, (int) Math.floor(Math.min(a.y, Math.min(b.y, c.y))));
        int maxY = Math.min(picture.getHeight() - 1, (int) Math.ceil(Math.max(a.y, Math.max(b.y, c.y))));
        var texture = quad.texture();
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                float px = x + 0.5F, py = y + 0.5F;
                float wa = ((b.x - px) * (c.y - py) - (b.y - py) * (c.x - px)) / area;
                float wb = ((c.x - px) * (a.y - py) - (c.y - py) * (a.x - px)) / area;
                float wc = 1 - wa - wb;
                if (wa < 0 || wb < 0 || wc < 0)
                    continue;
                float z = wa * a.z + wb * b.z + wc * c.z;
                int index = y * picture.getWidth() + x;
                if (z <= depth[index])
                    continue;
                float u = wa * quad.u()[ia] + wb * quad.u()[ib] + wc * quad.u()[ic];
                float v = wa * quad.v()[ia] + wb * quad.v()[ib] + wc * quad.v()[ic];
                int tu = Math.clamp((int) Math.floor(u), 0, texture.getWidth() - 1);
                int tv = Math.clamp((int) Math.floor(v), 0, texture.getHeight() - 1);
                int color = texture.getRGB(tu, tv);
                if (ARGB.alpha(color) < 26)
                    continue;
                depth[index] = z;
                picture.setRGB(x, y, ARGB.color(255, ARGB.scaleRGB(color, shade)));
            }
        }
    }

    // --- items' sprites ------------------------------------------------------------------------------------------------

    /**
     * An item's sprite as the GUI shows it flat: its model's {@code layer0}, or for one of MA's augments its two
     * layers in the augment's colours.
     */
    public static BufferedImage sprite(Item item) {
        if (item instanceof IAugmentProvider provider) {
            var augment = provider.getAugment();
            var base = DocCanvas.texture(Identifier.fromNamespaceAndPath("mysticalagriculture", "item/augment"));
            var tier = DocCanvas.texture(Identifier.fromNamespaceAndPath("mysticalagriculture", "item/augment_" + augment.getTier()));
            var sprite = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < base.getHeight(); y++)
                for (int x = 0; x < base.getWidth(); x++) {
                    int over = ARGB.multiply(tier.getRGB(x, y), 0xFF000000 | augment.getSecondaryColor());
                    int under = ARGB.multiply(base.getRGB(x, y), 0xFF000000 | augment.getPrimaryColor());
                    sprite.setRGB(x, y, ARGB.alpha(over) > 0 ? over : under);
                }
            return sprite;
        }
        var id = BuiltInRegistries.ITEM.getKey(item);
        var model = json("assets/" + id.getNamespace() + "/models/item/" + id.getPath() + ".json");
        return DocCanvas.texture(Identifier.parse(model.getAsJsonObject("textures").get("layer0").getAsString()));
    }

    // --- helpers -------------------------------------------------------------------------------------------------------

    private static final Map<Integer, BufferedImage> SOLIDS = new HashMap<>();

    /** A one-pixel texture of one colour. */
    private static BufferedImage solid(int color) {
        return SOLIDS.computeIfAbsent(color, c -> {
            var image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            image.setRGB(0, 0, c);
            return image;
        });
    }

    private static boolean opaque(BufferedImage sprite, int x, int y) {
        return x >= 0 && y >= 0 && x < sprite.getWidth() && y < sprite.getHeight() && ARGB.alpha(sprite.getRGB(x, y)) > 0;
    }

    private static float[] floats(JsonObject json, String key) {
        var array = json.getAsJsonArray(key);
        var floats = new float[array.size()];
        for (int i = 0; i < floats.length; i++)
            floats[i] = array.get(i).getAsFloat();
        return floats;
    }

    private static JsonObject json(String path) {
        try (var stream = TestGui.stream("/" + path)) {
            if (stream == null)
                throw new IllegalArgumentException("not found: " + path);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The transform the game gives a model: its coordinates (0 to 16) to a unit block centred on the origin. */
    public static Matrix4f centred() {
        return new Matrix4f().translate(-0.5F, -0.5F, -0.5F).scale(1 / 16F);
    }
}
