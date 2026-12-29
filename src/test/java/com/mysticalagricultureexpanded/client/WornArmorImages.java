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
 * Draws the docs' picture of the worn Awakened Supremium chestplate into {@code docs/images}, from the game's player
 * and armor models, MA's armor texture and this mod's shoulder plates. Only run when asked, with
 * {@code DOC_IMAGES=true ./gradlew test --tests '*WornArmorImages' --rerun}, since the picture is checked in.
 */
@EnabledIfEnvironmentVariable(named = "DOC_IMAGES", matches = "true")
class WornArmorImages {
    /** A view's size, in GUI pixels, and how many picture pixels a model pixel takes. */
    private static final int VIEW_W = 104, VIEW_H = 84, GAP = 6, LABEL = 12;
    private static final float PER_PIXEL = 15F;
    /** The two views: from the front and a little above, and from below, both from the wearer's right front. */
    private static final List<View> VIEWS = List.of(new View("Front", 12, 35), new View("From below", -38, 35));
    private static final List<String> UPPER_BODY = List.of("head", "body", "right_arm", "left_arm");

    private record View(String name, float pitch, float yaw) { }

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

        var steve = DocCanvas.texture(Identifier.parse("minecraft:entity/player/wide/steve"));
        var armor = DocCanvas.texture(ShoulderPlateTexture.ARMOR);
        var plates = DocCanvas.image("assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_shoulder_plates.png");
        assertNotNull(steve);
        assertNotNull(armor);
        assertNotNull(plates);

        int w = VIEWS.size() * VIEW_W + (VIEWS.size() - 1) * GAP, h = LABEL + VIEW_H;
        var comparison = DocCanvas.comparison("Awakened Supremium chestplate", "Worn, it gets the raised shoulder plates its item shows",
                new DocCanvas.Card(DocCanvas.Side.BEFORE, "Mystical Agriculture", "Plain shoulders, as on any armor"),
                new DocCanvas.Card(DocCanvas.Side.AFTER, "MA: Expanded", "Layered plates over each shoulder"), w, h);
        var canvas = comparison.canvas();
        for (int side = 0; side < 2; side++)
            for (int i = 0; i < VIEWS.size(); i++) {
                var view = VIEWS.get(i);
                int x = comparison.x(side) + i * (VIEW_W + GAP), y = comparison.y();
                canvas.text(view.name(), x + (VIEW_W - DocCanvas.width(view.name())) / 2.0, y, 0xFFAAAAAA, true);
                var picture = wearer(steve, armor, side == 1 ? plates : null)
                        .render(VIEW_W * SCALE, VIEW_H * SCALE, view(view), PER_PIXEL, DocModels.Shading.ENTITY);
                assertTrue(drawnInside(picture), view.name() + " fits its view");
                canvas.picture(picture, x, y + LABEL);
            }
        canvas.save(output("awakened-supremium-shoulder-plates.png"));
    }

    /** Steve's upper body in the chestplate, with the shoulder plates if {@code plates} isn't null. */
    private static DocModels wearer(BufferedImage steve, BufferedImage armor, BufferedImage plates) {
        var models = new DocModels();
        // the model's pixels as the game turns an entity facing south: +y up, its front towards +z
        Matrix4fc model = new Matrix4f().scale(1, -1, -1);
        var player = LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot();
        var chest = new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(
                HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F)).chest(), 64, 32).bakeRoot());
        for (var part : UPPER_BODY) {
            models.part(player.getChild(part), model, steve);
            models.part(chest.root().getChild(part), model, armor);
        }
        if (plates != null) {
            var baked = ShoulderPlates.createLayer().bakeRoot();
            models.part(baked.getChild(ShoulderPlates.RIGHT), onArm(model, chest.rightArm), plates);
            models.part(baked.getChild(ShoulderPlates.LEFT), onArm(model, chest.leftArm), plates);
        }
        return models;
    }

    /** Where {@link ShoulderPlateLayer} puts a plate: in its arm's space. */
    private static Matrix4f onArm(Matrix4fc model, ModelPart arm) {
        return new Matrix4f(model).translate(arm.x, arm.y, arm.z).rotateZYX(arm.zRot, arm.yRot, arm.xRot);
    }

    /** Looking at the shoulders: turned by the view's angles round the middle of the chest. */
    private static Matrix4f view(View view) {
        return new Matrix4f().rotateX((float) Math.toRadians(view.pitch())).rotateY((float) Math.toRadians(-view.yaw())).translate(0, 1, 0);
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
