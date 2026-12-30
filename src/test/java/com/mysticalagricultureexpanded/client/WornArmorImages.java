package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.testing.DetailedArmorOn;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

import static com.mysticalagricultureexpanded.testing.DocCanvas.SCALE;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Draws the docs' pictures of worn Awakened Supremium armor into {@code docs/images}, from the game's player and armor
 * models, MA's armor texture and this mod's reshaped helmet, chestplate, leggings and boots, shoulder plates and horns. Only run when asked, with
 * {@code DOC_IMAGES=true ./gradlew test --tests '*WornArmorImages' --rerun}, since the pictures are checked in.
 */
@ExtendWith(DetailedArmorOn.class)
@EnabledIfEnvironmentVariable(named = "DOC_IMAGES", matches = "true")
class WornArmorImages {
    /** A view's size, in GUI pixels, and how many picture pixels a model pixel takes: more for the leggings and boots, which are shorter. */
    private static final int VIEW_W = 104, VIEW_H = 84, GAP = 6, LABEL = 12;
    private static final float PER_PIXEL = 15F, LEGS_PER_PIXEL = 19F, FEET_PER_PIXEL = 30F;
    /** The two views: from the front and a little above, and from below, both from the wearer's right front. */
    private static final List<View> VIEWS = List.of(new View("Front", 12, 35, 1), new View("From below", -38, 35, 1));
    /** The horns' views: from the front, the side and behind, round the middle of the head and its horns. */
    private static final List<View> HORN_VIEWS = List.of(new View("Front", 8, 0, -4.5F), new View("Side", 6, 90, -4.5F),
            new View("From behind", 12, 145, -4.5F));
    /** The leggings' views: from the front and the side, round the middle of the legs and waist. */
    private static final List<View> LEG_VIEWS = List.of(new View("Front", 10, 35, 17), new View("Side", 6, 90, 17));
    /** The boots' views: from the front and the side, round the middle of the boots. */
    private static final List<View> FEET_VIEWS = List.of(new View("Front", 10, 35, 21), new View("Side", 6, 90, 21));
    private static final List<String> UPPER_BODY = List.of("head", "body", "right_arm", "left_arm");
    private static final List<String> LOWER_BODY = List.of("body", "right_leg", "left_leg");
    private static final List<String> LEGS = List.of("right_leg", "left_leg");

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
        assertTrue(ShoulderPlateLayer.shows(state), "the plates show on the chestplate with detailed armor on");
        draw("awakened-supremium-shoulder-plates.png", "Awakened Supremium chestplate", "Worn, it gets the raised shoulder plates its item shows",
                "Plain shoulders, as on any armor", "Layered plates over each shoulder", VIEWS, Worn.CHESTPLATE);
    }

    @Test
    void horns() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        assertTrue(HelmetHornLayer.shows(state), "the horns show on the helmet with detailed armor on");
        draw("awakened-supremium-horns.png", "Awakened Supremium helmet", "Worn, it gets the twisted horns its item shows",
                "A plain helmet, as on any armor", "Ringed horns, a smaller one under each", HORN_VIEWS, Worn.HELMET);
    }

    @Test
    void reshapedChestplate() {
        var state = new HumanoidRenderState();
        state.chestEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get());
        assertTrue(ChainmailChestplateLayer.shows(state) && ShoulderPlateLayer.shows(state), "reshaped, with its plates, with detailed armor on");
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.CHEST), "in place of MA's");
        draw("awakened-supremium-chestplate.png", "Awakened Supremium chestplate", "Worn, it's a mail shirt instead of MA's plain boxes",
                "Plain boxes, as on any armor", "Mail, a belt, a ringed hem and cuffs", VIEWS, Worn.CHAINMAIL_CHESTPLATE);
    }

    @Test
    void reshapedHelmet() {
        var state = new HumanoidRenderState();
        state.headEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
        assertTrue(RingedHelmetLayer.shows(state) && HelmetHornLayer.shows(state), "reshaped, with its horns, with detailed armor on");
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.HEAD), "in place of MA's");
        draw("awakened-supremium-helmet.png", "Awakened Supremium helmet", "Worn, it's a ringed helm instead of MA's plain box",
                "A plain box, as on any armor", "Rings, a crest, nose, cheek and neck guards", HORN_VIEWS, Worn.RINGED_HELMET);
    }

    @Test
    void reshapedLeggings() {
        var state = new HumanoidRenderState();
        state.legsEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
        assertTrue(PlatedLeggingsLayer.shows(state), "reshaped with detailed armor on");
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.LEGS), "in place of MA's");
        draw("awakened-supremium-leggings.png", "Awakened Supremium leggings", "Worn, they're plated instead of MA's plain boxes",
                "Plain boxes, as on any armor", "Lames, knee and shin plates, a belt", LEG_VIEWS, Worn.PLATED_LEGGINGS);
    }

    @Test
    void reshapedBoots() {
        var state = new HumanoidRenderState();
        state.feetEquipment = new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOOTS.get());
        assertTrue(RingedBootsLayer.shows(state), "reshaped with detailed armor on");
        assertTrue(ReshapedArmor.replaces(state, EquipmentSlot.FEET), "in place of MA's");
        draw("awakened-supremium-boots.png", "Awakened Supremium boots", "Worn, they're ringed boots instead of MA's plain boxes",
                "Plain boxes, as on any armor", "A cuff, rings, an ankle fan, a toe cap", FEET_VIEWS, Worn.RINGED_BOOTS);
    }

    /**
     * What's worn in a picture: the armor piece and the pieces this mod adds to it, on MA's piece or on the reshaped one
     * in its place.
     */
    private enum Worn {
        CHESTPLATE(EquipmentSlot.CHEST, false), CHAINMAIL_CHESTPLATE(EquipmentSlot.CHEST, true), HELMET(EquipmentSlot.HEAD, false),
        RINGED_HELMET(EquipmentSlot.HEAD, true), PLATED_LEGGINGS(EquipmentSlot.LEGS, true), RINGED_BOOTS(EquipmentSlot.FEET, true);

        final EquipmentSlot slot;
        final boolean reshaped;

        Worn(EquipmentSlot slot, boolean reshaped) {
            this.slot = slot;
            this.reshaped = reshaped;
        }

        /** The body parts the picture shows: the upper body, for leggings the lower, or for boots the legs. */
        List<String> parts() {
            return switch (this.slot) {
                case LEGS -> LOWER_BODY;
                case FEET -> LEGS;
                default -> UPPER_BODY;
            };
        }

        /** Whether the picture shows the lower body, whose feet must fit, cut off above. */
        boolean lower() {
            return this.slot == EquipmentSlot.LEGS || this.slot == EquipmentSlot.FEET;
        }

        /** How many picture pixels a model pixel takes. */
        float perPixel() {
            return switch (this.slot) {
                case LEGS -> LEGS_PER_PIXEL;
                case FEET -> FEET_PER_PIXEL;
                default -> PER_PIXEL;
            };
        }

        /** MA's texture for the piece. */
        Identifier armor() {
            return this.slot == EquipmentSlot.LEGS ? ArmorPieceTexture.LEGGINGS_ARMOR : ArmorPieceTexture.ARMOR;
        }

        /** The texture of the piece this mod adds to it, if any. */
        ArmorPieceTexture added() {
            return switch (this.slot) {
                case CHEST -> ArmorPieceTexture.SHOULDER_PLATES;
                case HEAD -> ArmorPieceTexture.HORNS;
                default -> null;
            };
        }

        /** The reshaped piece's texture. */
        ArmorPieceTexture reshapedTexture() {
            return switch (this.slot) {
                case CHEST -> ArmorPieceTexture.CHESTPLATE;
                case HEAD -> ArmorPieceTexture.HELMET;
                case FEET -> ArmorPieceTexture.BOOTS;
                default -> ArmorPieceTexture.LEGGINGS;
            };
        }
    }

    private static void draw(String file, String title, String subtitle, String before, String after, List<View> views, Worn worn) {
        var steve = DocCanvas.texture(Identifier.parse("minecraft:entity/player/wide/steve"));
        var armor = DocCanvas.texture(worn.armor());
        var added = worn.added() == null ? null : DocCanvas.image(worn.added().shipped);
        var reshaped = DocCanvas.image(worn.reshapedTexture().shipped);
        assertNotNull(steve);
        assertNotNull(armor);
        assertTrue(worn.added() == null || added != null);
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
                        .render(VIEW_W * SCALE, VIEW_H * SCALE, view(view), worn.perPixel(), DocModels.Shading.ENTITY);
                assertTrue(drawnInside(picture, worn.lower()), view.name() + " fits its view");
                canvas.picture(picture, x, y + LABEL);
            }
        canvas.save(output(file));
    }

    /** This mod's textures for a picture: of the pieces it adds (null if none), and of the reshaped piece. */
    private record Textures(BufferedImage added, BufferedImage reshaped) { }

    /** Steve's upper or lower body in the worn armor piece, as in MA if {@code expanded} is null, else as this mod draws it, with these textures. */
    private static DocModels wearer(BufferedImage steve, BufferedImage armor, Worn worn, Textures expanded) {
        var models = new DocModels();
        // the model's pixels as the game turns an entity facing south: +y up, its front towards +z
        Matrix4fc model = new Matrix4f().scale(1, -1, -1);
        var player = LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot();
        var meshes = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F));
        var mesh = switch (worn.slot) {
            case CHEST -> meshes.chest();
            case LEGS -> meshes.legs();
            case FEET -> meshes.feet();
            default -> meshes.head();
        };
        var piece = new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
        for (var part : worn.parts()) {
            models.part(player.getChild(part), model, steve);
            // the reshaped piece is drawn in place of MA's
            if (expanded == null || !worn.reshaped)
                models.part(piece.root().getChild(part), model, armor);
        }
        if (expanded == null)
            return models;
        if (worn.slot == EquipmentSlot.FEET) {
            var boots = RingedBoots.createLayer().bakeRoot();
            models.part(boots.getChild(RingedBoots.RIGHT_BOOT), onPart(model, piece.rightLeg), expanded.reshaped());
            models.part(boots.getChild(RingedBoots.LEFT_BOOT), onPart(model, piece.leftLeg), expanded.reshaped());
        } else if (worn.slot == EquipmentSlot.LEGS) {
            var leggings = PlatedLeggings.createLayer().bakeRoot();
            models.part(leggings.getChild(PlatedLeggings.WAIST), onPart(model, piece.body), expanded.reshaped());
            models.part(leggings.getChild(PlatedLeggings.RIGHT_LEG), onPart(model, piece.rightLeg), expanded.reshaped());
            models.part(leggings.getChild(PlatedLeggings.LEFT_LEG), onPart(model, piece.leftLeg), expanded.reshaped());
        } else if (worn.slot == EquipmentSlot.CHEST) {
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

    /**
     * Whether the picture's edges are clear, so nothing that matters was cut off: but the waist, or for the lower body
     * ({@code lower}) the chest.
     */
    private static boolean drawnInside(BufferedImage picture, boolean lower) {
        int edge = lower ? picture.getHeight() - 1 : 0;
        boolean any = false;
        for (int y = 0; y < picture.getHeight(); y++)
            for (int x = 0; x < picture.getWidth(); x++)
                if (picture.getRGB(x, y) >>> 24 > 0) {
                    any = true;
                    if (x == 0 || x == picture.getWidth() - 1 || y == edge)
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
