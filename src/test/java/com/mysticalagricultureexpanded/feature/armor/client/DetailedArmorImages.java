package com.mysticalagricultureexpanded.feature.armor.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.testing.DetailedArmorOn;
import com.mysticalagricultureexpanded.testing.DocCanvas;
import com.mysticalagricultureexpanded.testing.DocModels;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.extension.ExtendWith;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static com.mysticalagricultureexpanded.testing.DocCanvas.SCALE;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Draws the docs' pictures of detailed armor into {@code docs/images}: MA's Awakened Supremium pieces beside this mod's,
 * and the whole set on Steve, from the game's player and armor models, MA's armor textures and this mod's models and
 * textures. Only run when asked, with {@code DOC_IMAGES=true ./gradlew test --tests '*DetailedArmorImages' --rerun},
 * since the pictures are checked in.
 */
@ExtendWith(DetailedArmorOn.class)
@EnabledIfEnvironmentVariable(named = "DOC_IMAGES", matches = "true")
class DetailedArmorImages {
    /** The pieces in the order they're shown, top to bottom. */
    private static final List<EquipmentSlot> SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    /** Picture pixels a model pixel takes: for the pieces, and for the whole set. */
    private static final float PIECE_PER_PIXEL = 15F, SET_PER_PIXEL = 12F;
    /** What a render is drawn into before it's cut to what it shows, in GUI pixels. */
    private static final int RENDER_W = 180, RENDER_H = 160;
    /** Space between the pieces, between the set's views, and the views' labels. */
    private static final int ROW_GAP = 8, COLUMN_GAP = 12, LABEL = 12;
    /** The pieces' view: from the front and a little above, from the wearer's right front. */
    private static final float PIECE_PITCH = 15, PIECE_YAW = 30;
    /** The set's views: from the front and from behind, round the middle of the player and its horns. */
    private static final List<View> SET_VIEWS = List.of(new View("Front", 8, 30, 4), new View("Back", 8, 150, 4));
    /** The model's pixels as the game turns an entity facing south: +y up, its front towards +z. */
    private static final Matrix4fc MODEL = new Matrix4f().scale(1, -1, -1);

    /** A view: turned by {@code pitch} and {@code yaw} round the model's middle at height {@code y} (pixels, +y down). */
    private record View(String name, float pitch, float yaw, float y) { }

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void pieces() {
        var state = wearing();
        for (var slot : SLOTS)
            assertTrue(ReshapedArmor.replaces(state, slot), slot + " is drawn in place of MA's");
        assertTrue(ShoulderPlateLayer.shows(state) && HelmetHornLayer.shows(state), "with the plates and horns");

        // each piece on its own, round its middle
        var before = new ArrayList<BufferedImage>();
        var after = new ArrayList<BufferedImage>();
        for (var slot : SLOTS) {
            var view = new View("", PIECE_PITCH, PIECE_YAW, middle(slot));
            before.add(render(ma(new DocModels(), slot), view, PIECE_PER_PIXEL));
            after.add(render(expanded(new DocModels(), slot, false), view, PIECE_PER_PIXEL));
        }
        int w = 0, h = ROW_GAP * (SLOTS.size() - 1);
        var rows = new int[SLOTS.size()];
        for (int i = 0; i < SLOTS.size(); i++) {
            w = Math.max(w, Math.max(gui(before.get(i).getWidth()), gui(after.get(i).getWidth())));
            rows[i] = Math.max(gui(before.get(i).getHeight()), gui(after.get(i).getHeight()));
            h += rows[i];
        }
        var comparison = DocCanvas.comparison("Awakened Supremium armor", null, new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture"),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded"), w, h);
        for (int side = 0; side < 2; side++) {
            int y = comparison.y();
            for (int i = 0; i < SLOTS.size(); i++) {
                place(comparison.canvas(), (side == 0 ? before : after).get(i), comparison.x(side), y, w, rows[i]);
                y += rows[i] + ROW_GAP;
            }
        }
        comparison.canvas().save(output("detailed-armor-pieces.png"));
    }

    @Test
    void set() {
        var state = wearing();
        assertTrue(ChainmailChestplateLayer.shows(state), "the leggings' waist is left out under the reshaped chestplate");

        var before = new ArrayList<BufferedImage>();
        var after = new ArrayList<BufferedImage>();
        for (var view : SET_VIEWS) {
            var ma = steve(new DocModels());
            var expanded = steve(new DocModels());
            for (var slot : SLOTS) {
                ma(ma, slot);
                expanded(expanded, slot, true);
            }
            before.add(render(ma, view, SET_PER_PIXEL));
            after.add(render(expanded, view, SET_PER_PIXEL));
        }
        int column = 0, tallest = 0;
        for (var picture : concat(before, after)) {
            column = Math.max(column, gui(picture.getWidth()));
            tallest = Math.max(tallest, gui(picture.getHeight()));
        }
        int w = SET_VIEWS.size() * column + (SET_VIEWS.size() - 1) * COLUMN_GAP, h = LABEL + tallest;
        var comparison = DocCanvas.comparison("Awakened Supremium armor", "The whole set on a player",
                new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture"), new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded"), w, h);
        var canvas = comparison.canvas();
        for (int side = 0; side < 2; side++)
            for (int i = 0; i < SET_VIEWS.size(); i++) {
                var name = SET_VIEWS.get(i).name();
                int x = comparison.x(side) + i * (column + COLUMN_GAP), y = comparison.y();
                canvas.text(name, x + (column - DocCanvas.width(name)) / 2.0, y, 0xFFAAAAAA, true);
                // standing on the same floor
                var picture = (side == 0 ? before : after).get(i);
                canvas.picture(picture, x + (column - picture.getWidth() / (double) SCALE) / 2, y + LABEL + tallest - picture.getHeight() / (double) SCALE);
            }
        canvas.save(output("detailed-armor-set.png"));
    }

    /** A wearer in the whole Awakened Supremium set. */
    private static HumanoidRenderState wearing() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        state.chestEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get());
        state.legsEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
        state.feetEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOOTS.get());
        return state;
    }

    /** Steve, standing. */
    private static DocModels steve(DocModels models) {
        var skin = DocCanvas.texture(Identifier.parse("minecraft:entity/player/wide/steve"));
        assertNotNull(skin);
        var player = LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot();
        for (var part : List.of("head", "body", "right_arm", "left_arm", "right_leg", "left_leg"))
            models.part(player.getChild(part), MODEL, skin);
        return models;
    }

    /** MA's piece in a slot, as the armor layer draws it. */
    private static DocModels ma(DocModels models, EquipmentSlot slot) {
        var texture = DocCanvas.texture(slot == EquipmentSlot.LEGS ? ArmorPieceTexture.LEGGINGS_ARMOR : ArmorPieceTexture.ARMOR);
        assertNotNull(texture);
        var piece = armorModel(slot);
        for (var part : switch (slot) {
            case HEAD -> List.of("head");
            case CHEST -> List.of("body", "right_arm", "left_arm");
            case LEGS -> List.of("body", "right_leg", "left_leg");
            default -> List.of("right_leg", "left_leg");
        })
            models.part(piece.root().getChild(part), MODEL, texture);
        return models;
    }

    /**
     * This mod's piece in a slot, as its layers draw it in place of MA's, each part on the joint the armor layer's
     * model has it on. The leggings' waist is left out under the reshaped chestplate ({@code underChestplate}).
     */
    private static DocModels expanded(DocModels models, EquipmentSlot slot, boolean underChestplate) {
        var piece = armorModel(slot);
        switch (slot) {
            case HEAD -> {
                var helmet = texture(ArmorPieceTexture.HELMET);
                models.part(RingedHelmet.createLayer().bakeRoot().getChild(RingedHelmet.HELMET), onPart(piece.head), helmet);
                models.part(HelmetHorns.createLayer().bakeRoot().getChild(HelmetHorns.HORNS), onPart(piece.head), texture(ArmorPieceTexture.HORNS));
            }
            case CHEST -> {
                var mail = ChainmailChestplate.createLayer().bakeRoot();
                var chestplate = texture(ArmorPieceTexture.CHESTPLATE);
                models.part(mail.getChild(ChainmailChestplate.BODY), onPart(piece.body), chestplate);
                models.part(mail.getChild(ChainmailChestplate.RIGHT_ARM), onPart(piece.rightArm), chestplate);
                models.part(mail.getChild(ChainmailChestplate.LEFT_ARM), onPart(piece.leftArm), chestplate);
                var plates = ShoulderPlates.createLayer().bakeRoot();
                var plate = texture(ArmorPieceTexture.SHOULDER_PLATES);
                models.part(plates.getChild(ShoulderPlates.RIGHT), onPart(piece.rightArm), plate);
                models.part(plates.getChild(ShoulderPlates.LEFT), onPart(piece.leftArm), plate);
            }
            case LEGS -> {
                var leggings = PlatedLeggings.createLayer().bakeRoot();
                var texture = texture(ArmorPieceTexture.LEGGINGS);
                if (!underChestplate)
                    models.part(leggings.getChild(PlatedLeggings.WAIST), onPart(piece.body), texture);
                models.part(leggings.getChild(PlatedLeggings.RIGHT_LEG), onPart(piece.rightLeg), texture);
                models.part(leggings.getChild(PlatedLeggings.LEFT_LEG), onPart(piece.leftLeg), texture);
            }
            default -> {
                var boots = RingedBoots.createLayer().bakeRoot();
                var texture = texture(ArmorPieceTexture.BOOTS);
                models.part(boots.getChild(RingedBoots.RIGHT_BOOT), onPart(piece.rightLeg), texture);
                models.part(boots.getChild(RingedBoots.LEFT_BOOT), onPart(piece.leftLeg), texture);
            }
        }
        return models;
    }

    /** The armor layer's model for a slot, standing. */
    private static HumanoidModel<HumanoidRenderState> armorModel(EquipmentSlot slot) {
        var meshes = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F));
        var mesh = switch (slot) {
            case HEAD -> meshes.head();
            case CHEST -> meshes.chest();
            case LEGS -> meshes.legs();
            default -> meshes.feet();
        };
        return new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
    }

    /** Where a piece's middle is, in model pixels down from the neck: the helmet with its horns, the chestplate, leggings, boots. */
    private static float middle(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> -7;
            case CHEST -> 6;
            case LEGS -> 14;
            default -> 21;
        };
    }

    private static BufferedImage texture(ArmorPieceTexture texture) {
        var image = DocCanvas.image(texture.shipped);
        assertNotNull(image, texture.shipped);
        return image;
    }

    /** Where {@link ArmorPieceLayer} puts a piece: in its joint's space. */
    private static Matrix4f onPart(ModelPart joint) {
        return new Matrix4f(MODEL).translate(joint.x, joint.y, joint.z).rotateZYX(joint.zRot, joint.yRot, joint.xRot);
    }

    /** The models from a view, cut to what they show, which must not reach the render's edges. */
    private static BufferedImage render(DocModels models, View view, float perPixel) {
        var view4 = new Matrix4f().rotateX((float) Math.toRadians(view.pitch())).rotateY((float) Math.toRadians(-view.yaw())).translate(0, view.y(), 0);
        var picture = models.render(RENDER_W * SCALE, RENDER_H * SCALE, view4, perPixel, DocModels.Shading.ENTITY);
        int x0 = picture.getWidth(), y0 = picture.getHeight(), x1 = -1, y1 = -1;
        for (int y = 0; y < picture.getHeight(); y++)
            for (int x = 0; x < picture.getWidth(); x++)
                if (picture.getRGB(x, y) >>> 24 > 0) {
                    x0 = Math.min(x0, x);
                    y0 = Math.min(y0, y);
                    x1 = Math.max(x1, x);
                    y1 = Math.max(y1, y);
                }
        assertTrue(x1 >= 0, "something is drawn");
        assertFalse(x0 == 0 || y0 == 0 || x1 == picture.getWidth() - 1 || y1 == picture.getHeight() - 1, "it fits the render");
        return picture.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1);
    }

    /** Lays a picture in the middle of a {@code w} by {@code h} space at {@code (x, y)}, in GUI pixels. */
    private static void place(DocCanvas canvas, BufferedImage picture, int x, int y, int w, int h) {
        canvas.picture(picture, x + (w - picture.getWidth() / (double) SCALE) / 2, y + (h - picture.getHeight() / (double) SCALE) / 2);
    }

    private static List<BufferedImage> concat(List<BufferedImage> a, List<BufferedImage> b) {
        var all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }

    /** A size in picture pixels, in GUI pixels, rounded up. */
    private static int gui(int pixels) {
        return (pixels + SCALE - 1) / SCALE;
    }

    private static File output(String name) {
        var dir = new File("").getAbsoluteFile();
        while (dir != null && !new File(dir, "settings.gradle").exists())
            dir = dir.getParentFile();
        if (dir == null)
            throw new IllegalStateException("no project folder above " + new File("").getAbsolutePath());
        return new File(dir, "docs/images/" + name);
    }
}
