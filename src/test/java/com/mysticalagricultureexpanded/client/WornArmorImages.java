package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.testing.DocCanvas;
import com.mysticalagricultureexpanded.testing.DocModels;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import static com.mysticalagricultureexpanded.testing.DocCanvas.SCALE;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Draws the docs' pictures of worn Awakened Supremium armor into {@code docs/images}, from the game's player and armor
 * models, MA's armor texture and this mod's reshaped helmet and chestplate, shoulder plates and horns. Only run when asked, with
 * {@code DOC_IMAGES=true ./gradlew test --tests '*WornArmorImages' --rerun}, since the pictures are checked in.
 */
@EnabledIfEnvironmentVariable(named = "DOC_IMAGES", matches = "true")
class WornArmorImages {
    /** A view's size, in GUI pixels, and how many picture pixels a model pixel takes. */
    private static final int VIEW_W = 104, VIEW_H = 84, GAP = 6, LABEL = 12;
    private static final float PER_PIXEL = 15F;
    /** The two views: from the front and a little above, and from below, both from the wearer's right front. */
    private static final List<View> VIEWS = List.of(new View("Front", 12, 35, 1), new View("From below", -38, 35, 1));
    /** The horns' views: from the front, the side and behind, round the middle of the head and its horns. */
    private static final List<View> HORN_VIEWS = List.of(new View("Front", 8, 0, -4.5F), new View("Side", 6, 90, -4.5F),
            new View("From behind", 12, 145, -4.5F));
    private static final List<String> UPPER_BODY = List.of("head", "body", "right_arm", "left_arm");

    /** A view: turned by {@code pitch} and {@code yaw} round the model's middle at height {@code y} (pixels, +y down). */
    private record View(String name, float pitch, float yaw, float y) { }

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void shoulderPlates() {
        var state = new HumanoidRenderState();
        state.chestEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get());
        assertTrue(ShoulderPlateLayer.shows(state), "the plates show on the chestplate by default");
        draw("awakened-supremium-shoulder-plates.png", "Awakened Supremium chestplate", "Worn, it gets the raised shoulder plates its item shows",
                "Plain shoulders, as on any armor", "Layered plates over each shoulder", VIEWS, Worn.CHESTPLATE);
    }

    @Test
    void horns() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        assertTrue(HelmetHornLayer.shows(state), "the horns show on the helmet by default");
        draw("awakened-supremium-horns.png", "Awakened Supremium helmet", "Worn, it gets the twisted horns its item shows",
                "A plain helmet, as on any armor", "Ringed horns, a smaller one under each", HORN_VIEWS, Worn.HELMET);
    }

    @Test
    void reshapedChestplate() {
        var state = new HumanoidRenderState();
        state.chestEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get());
        assertTrue(ChainmailChestplateLayer.shows(state) && ShoulderPlateLayer.shows(state), "reshaped, with its plates, by default");
        assertTrue(ReshapedArmor.replaces(state, net.minecraft.world.entity.EquipmentSlot.CHEST), "in place of MA's");
        draw("awakened-supremium-chestplate.png", "Awakened Supremium chestplate", "Worn, it's a mail shirt instead of MA's plain boxes",
                "Plain boxes, as on any armor", "Mail, a belt, a ringed hem and cuffs", VIEWS, Worn.CHAINMAIL_CHESTPLATE);
    }

    @Test
    void reshapedHelmet() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        assertTrue(RingedHelmetLayer.shows(state) && HelmetHornLayer.shows(state), "reshaped, with its horns, by default");
        assertTrue(ReshapedArmor.replaces(state, net.minecraft.world.entity.EquipmentSlot.HEAD), "in place of MA's");
        draw("awakened-supremium-helmet.png", "Awakened Supremium helmet", "Worn, it's a ringed helm instead of MA's plain box",
                "A plain box, as on any armor", "Rings, a crest, nose, cheek and neck guards", HORN_VIEWS, Worn.RINGED_HELMET);
    }

    /**
     * What's worn in a picture: the armor piece and the pieces this mod adds to it, on MA's piece or on the reshaped one
     * in its place.
     */
    private enum Worn {
        CHESTPLATE(true, false), CHAINMAIL_CHESTPLATE(true, true), HELMET(false, false), RINGED_HELMET(false, true);

        final boolean chest, reshaped;

        Worn(boolean chest, boolean reshaped) {
            this.chest = chest;
            this.reshaped = reshaped;
        }
    }

    private static void draw(String file, String title, String subtitle, String before, String after, List<View> views, Worn worn) {
        var steve = DocCanvas.texture(Identifier.parse("minecraft:entity/player/wide/steve"));
        var armor = DocCanvas.texture(ArmorPieceTexture.ARMOR);
        var added = DocCanvas.image((worn.chest ? ArmorPieceTexture.SHOULDER_PLATES : ArmorPieceTexture.HORNS).shipped);
        var reshaped = DocCanvas.image((worn.chest ? ArmorPieceTexture.CHESTPLATE : ArmorPieceTexture.HELMET).shipped);
        assertNotNull(steve);
        assertNotNull(armor);
        assertNotNull(added);
        assertNotNull(reshaped);

        int w = views.size() * VIEW_W + (views.size() - 1) * GAP, h = LABEL + VIEW_H;
        var comparison = DocCanvas.comparison(title, subtitle, new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture", before),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded", after), w, h);
        var canvas = comparison.canvas();
        for (int side = 0; side < 2; side++)
            for (int i = 0; i < views.size(); i++) {
                var view = views.get(i);
                int x = comparison.x(side) + i * (VIEW_W + GAP), y = comparison.y();
                canvas.text(view.name(), x + (VIEW_W - DocCanvas.width(view.name())) / 2.0, y, 0xFFAAAAAA, true);
                var picture = wearer(steve, armor, worn, side == 1 ? new Textures(added, reshaped) : null)
                        .render(VIEW_W * SCALE, VIEW_H * SCALE, view(view), PER_PIXEL, DocModels.Shading.ENTITY);
                assertTrue(drawnInside(picture), view.name() + " fits its view");
                canvas.picture(picture, x, y + LABEL);
            }
        canvas.save(output(file));
    }

    /** This mod's textures for a picture: of the pieces it adds, and of the reshaped piece. */
    private record Textures(BufferedImage added, BufferedImage reshaped) { }

    /** Steve's upper body in the worn armor piece, as in MA if {@code expanded} is null, else as this mod draws it, with these textures. */
    private static DocModels wearer(BufferedImage steve, BufferedImage armor, Worn worn, Textures expanded) {
        var models = new DocModels();
        // the model's pixels as the game turns an entity facing south: +y up, its front towards +z
        Matrix4fc model = new Matrix4f().scale(1, -1, -1);
        var player = LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot();
        var meshes = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F));
        var piece = new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(worn.chest ? meshes.chest() : meshes.head(), 64, 32).bakeRoot());
        for (var part : UPPER_BODY) {
            models.part(player.getChild(part), model, steve);
            // the reshaped piece is drawn in place of MA's
            if (expanded == null || !worn.reshaped)
                models.part(piece.root().getChild(part), model, armor);
        }
        if (expanded == null)
            return models;
        if (worn.chest) {
            if (worn.reshaped) {
                var mail = ChainmailChestplate.createLayer().bakeRoot();
                models.part(mail.getChild(ChainmailChestplate.BODY), onPart(model, piece.body), expanded.reshaped());
                models.part(mail.getChild(ChainmailChestplate.RIGHT_ARM), onPart(model, piece.rightArm), expanded.reshaped());
                models.part(mail.getChild(ChainmailChestplate.LEFT_ARM), onPart(model, piece.leftArm), expanded.reshaped());
            }
            var baked = ShoulderPlates.createLayer().bakeRoot();
            models.part(baked.getChild(ShoulderPlates.RIGHT), onPart(model, piece.rightArm), expanded.added());
            models.part(baked.getChild(ShoulderPlates.LEFT), onPart(model, piece.leftArm), expanded.added());
        } else {
            if (worn.reshaped)
                models.part(RingedHelmet.createLayer().bakeRoot().getChild(RingedHelmet.HELMET), onPart(model, piece.head), expanded.reshaped());
            models.part(HelmetHorns.createLayer().bakeRoot().getChild(HelmetHorns.HORNS), onPart(model, piece.head), expanded.added());
        }
        return models;
    }

    /** Where {@link ArmorPieceLayer} puts a piece: in its joint's space. */
    private static Matrix4f onPart(Matrix4fc model, ModelPart joint) {
        return new Matrix4f(model).translate(joint.x, joint.y, joint.z).rotateZYX(joint.zRot, joint.yRot, joint.xRot);
    }

    /** Looking at the wearer: turned by the view's angles. */
    private static Matrix4f view(View view) {
        return new Matrix4f().rotateX((float) Math.toRadians(view.pitch())).rotateY((float) Math.toRadians(-view.yaw())).translate(0, view.y(), 0);
    }

    /** Whether the picture's edges are clear, so nothing that matters was cut off but the waist. */
    private static boolean drawnInside(BufferedImage picture) {
        boolean any = false;
        for (int y = 0; y < picture.getHeight(); y++)
            for (int x = 0; x < picture.getWidth(); x++)
                if (picture.getRGB(x, y) >>> 24 > 0) {
                    any = true;
                    if (x == 0 || x == picture.getWidth() - 1 || y == 0)
                        return false;
                }
        return any;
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
