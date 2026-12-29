package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What the shoulder plate layer draws, and where: on the worn Awakened Supremium chestplate only, following the arms. */
class ShoulderPlateLayerTest {
    private static final int LIGHT = 0xF000F0;
    private static final int OUTLINE = 0x123456;

    private record Submit(int order, ModelPart part, RenderType type, int light, int overlay, int outline, Matrix4f pose) { }

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void drawsBothPlatesOnTheAwakenedSupremiumChestplate() {
        var layer = new Layer();
        var submits = layer.submit(state(chestplate()));
        assertEquals(2, submits.size());
        assertSame(layer.plates.getChild(ShoulderPlates.RIGHT), submits.get(0).part());
        assertSame(layer.plates.getChild(ShoulderPlates.LEFT), submits.get(1).part());
        for (var submit : submits) {
            // as the armor layer draws the armor
            assertEquals(1, submit.order());
            assertEquals(RenderTypes.armorCutoutNoCull(ShoulderPlates.TEXTURE), submit.type());
            assertEquals(LIGHT, submit.light());
            assertEquals(OverlayTexture.NO_OVERLAY, submit.overlay());
            assertEquals(OUTLINE, submit.outline());
        }
    }

    @Test
    void drawsTheGlintAfterwardsWhenTheChestplateHasOne() {
        var stack = chestplate();
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        var submits = new Layer().submit(state(stack));
        assertEquals(4, submits.size());
        assertEquals(List.of(1, 2, 1, 2), submits.stream().map(Submit::order).toList());
        assertEquals(RenderTypes.armorEntityGlint(), submits.get(1).type());
        assertEquals(RenderTypes.armorEntityGlint(), submits.get(3).type());
    }

    @Test
    void drawsNothingWhenTurnedOff() {
        TestConfig.with(ModConfigs.WORN_ARMOR_CHANGES_ENABLED, false, () -> assertEquals(0, new Layer().submit(state(chestplate())).size()));
        TestConfig.with(ModConfigs.WORN_ARMOR_SHOULDER_PLATES, false, () -> assertEquals(0, new Layer().submit(state(chestplate())).size()));
    }

    @Test
    void drawsNothingOnOtherChestsOrBabies() {
        var layer = new Layer();
        assertEquals(0, layer.submit(state(ItemStack.EMPTY)).size());
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.SUPREMIUM_CHESTPLATE.get()))).size());
        assertEquals(0, layer.submit(state(new ItemStack(Items.DIAMOND_CHESTPLATE))).size());
        // worn elsewhere: the asset is the chestplate's, but not on the chest
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()))).size());
        var baby = state(chestplate());
        baby.isBaby = true;
        assertEquals(0, layer.submit(baby).size());
    }

    @Test
    void eachPlateSitsOnItsArmsPivot() {
        var submits = new Layer().submit(state(chestplate()));
        // the armor's arms pivot at x -5 and 5, y 2, in pixels
        assertEquals(new Vector3f(-5, 2, 0), origin(submits.get(0)));
        assertEquals(new Vector3f(5, 2, 0), origin(submits.get(1)));
    }

    @Test
    void platesFollowTheArmsAsTheWearerMoves() {
        var layer = new Layer();
        var crouching = state(chestplate());
        crouching.isCrouching = true;
        var swinging = state(chestplate());
        swinging.attackTime = 0.3F;
        var standing = state(chestplate());
        for (var state : List.of(crouching, swinging, standing)) {
            // posed by the state drawn, not whatever the chest model was last posed for
            layer.chest.setupAnim(state == standing ? crouching : standing);
            var submits = layer.submit(state);
            var expected = new Layer();
            expected.chest.setupAnim(state);
            assertEquals(arm(expected.chest, expected.chest.rightArm), submits.get(0).pose());
            assertEquals(arm(expected.chest, expected.chest.leftArm), submits.get(1).pose());
        }
        // and the pose does change
        var crouched = layer.submit(crouching).get(0).pose();
        var stood = layer.submit(standing).get(0).pose();
        assertTrue(!crouched.equals(stood, 1e-4F));
    }

    @Test
    void theFieldsTheLayerReachesExist() throws NoSuchFieldException {
        assertEquals(List.class, LivingEntityRenderer.class.getDeclaredField("layers").getType());
        assertEquals(ArmorModelSet.class, HumanoidArmorLayer.class.getDeclaredField("modelSet").getType());
    }

    private static Vector3f origin(Submit submit) {
        return submit.pose().getTranslation(new Vector3f()).mul(16);
    }

    private static Matrix4f arm(HumanoidModel<?> chest, ModelPart arm) {
        var pose = new PoseStack();
        chest.root().translateAndRotate(pose);
        arm.translateAndRotate(pose);
        return pose.last().pose();
    }

    private static ItemStack chestplate() {
        return new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get());
    }

    private static HumanoidRenderState state(ItemStack chest) {
        var state = new HumanoidRenderState();
        state.chestEquipment = chest;
        state.outlineColor = OUTLINE;
        return state;
    }

    /** The layer on vanilla's adult armor models, recording what it submits. */
    private static final class Layer {
        final HumanoidModel<HumanoidRenderState> chest = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F))
                .map(mesh -> new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(mesh, 64, 32).bakeRoot())).chest();
        final ModelPart plates = ShoulderPlates.createLayer().bakeRoot();
        final ShoulderPlateLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> layer =
                new ShoulderPlateLayer<>(() -> this.chest, this.chest, this.plates);

        List<Submit> submit(HumanoidRenderState state) {
            var submits = new ArrayList<Submit>();
            var collector = (SubmitNodeCollector) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { SubmitNodeCollector.class },
                    (proxy, method, args) -> {
                        if (!method.getName().equals("order"))
                            throw new AssertionError("unexpected " + method);
                        int order = (int) args[0];
                        return Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] { OrderedSubmitNodeCollector.class },
                                (p, m, a) -> {
                                    if (!m.getName().equals("submitModelPart") || a.length != 11)
                                        throw new AssertionError("unexpected " + m);
                                    submits.add(new Submit(order, (ModelPart) a[0], (RenderType) a[2], (int) a[3], (int) a[4], (int) a[10],
                                            new Matrix4f(((PoseStack) a[1]).last().pose())));
                                    return null;
                                });
                    });
            var pose = new PoseStack();
            this.layer.submit(pose, collector, LIGHT, state, 0, 0);
            assertTrue(pose.isEmpty(), "pose stack left as it was");
            return submits;
        }
    }
}
