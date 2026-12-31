package com.mysticalagricultureexpanded.feature.armor.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceSubmits.Submit;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.DetailedArmorOn;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceSubmits.LIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What the helmet horn layer draws, and where: on the worn Awakened Supremium helmet only, following the head. */
@ExtendWith(DetailedArmorOn.class)
class HelmetHornLayerTest {
    private static final int OUTLINE = 0x123456;

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void drawsTheHornsOnTheAwakenedSupremiumHelmet() {
        var layer = new Layer();
        var submits = layer.submit(state(helmet()));
        assertEquals(1, submits.size());
        var submit = submits.getFirst();
        assertSame(layer.horns.getChild(HelmetHorns.HORNS), submit.part());
        // as the armor layer draws the armor
        assertEquals(1, submit.order());
        assertEquals(RenderTypes.armorCutoutNoCull(HelmetHorns.TEXTURE), submit.type());
        assertEquals(LIGHT, submit.light());
        assertEquals(OverlayTexture.NO_OVERLAY, submit.overlay());
        assertEquals(OUTLINE, submit.outline());
    }

    @Test
    void drawsTheGlintAfterwardsWhenTheHelmetHasOne() {
        var stack = helmet();
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        var submits = new Layer().submit(state(stack));
        assertEquals(List.of(1, 2), submits.stream().map(Submit::order).toList());
        assertEquals(RenderTypes.armorEntityGlint(), submits.get(1).type());
        assertSame(submits.get(0).part(), submits.get(1).part());
    }

    @Test
    void drawsNothingWhenTurnedOff() {
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertEquals(0, new Layer().submit(state(helmet())).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_HORNS, false, () -> assertEquals(0, new Layer().submit(state(helmet())).size()));
        // and the horns switch leaves the shoulder plates alone
        TestConfig.with(ModConfigs.DETAILED_ARMOR_HORNS, false, () -> assertTrue(ModConfigs.awakenedSupremiumShoulderPlates()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_SHOULDER_PLATES, false, () -> assertEquals(1, new Layer().submit(state(helmet())).size()));
    }

    @Test
    void drawsNothingOnOtherHelmetsOrBabies() {
        var layer = new Layer();
        assertEquals(0, layer.submit(state(ItemStack.EMPTY)).size());
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.SUPREMIUM_HELMET.get()))).size());
        assertEquals(0, layer.submit(state(new ItemStack(Items.DIAMOND_HELMET))).size());
        // worn elsewhere: the asset is the helmet's, but not on the head
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.AWAKENED_SUPREMIUM_CHESTPLATE.get()))).size());
        var baby = state(helmet());
        baby.isBaby = true;
        assertEquals(0, layer.submit(baby).size());
    }

    @Test
    void hornsSitOnTheHeadsPivot() {
        assertEquals(new Vector3f(0, 0, 0), new Layer().submit(state(helmet())).getFirst().origin());
    }

    @Test
    void hornsFollowTheHeadAsTheWearerMoves() {
        var layer = new Layer();
        var crouching = state(helmet());
        crouching.isCrouching = true;
        var looking = state(helmet());
        looking.yRot = 40;
        looking.xRot = -25;
        var standing = state(helmet());
        for (var state : List.of(crouching, looking, standing)) {
            // posed by the state drawn, not whatever the head model was last posed for
            layer.head.setupAnim(state == standing ? crouching : standing);
            var expected = new Layer();
            expected.head.setupAnim(state);
            assertEquals(head(expected.head), layer.submit(state).getFirst().pose());
        }
        // and the pose does change
        var stood = layer.submit(standing).getFirst().pose();
        assertTrue(!layer.submit(crouching).getFirst().pose().equals(stood, 1e-4F));
        assertTrue(!layer.submit(looking).getFirst().pose().equals(stood, 1e-4F));
    }

    private static Matrix4f head(HumanoidModel<?> model) {
        var pose = new PoseStack();
        model.root().translateAndRotate(pose);
        model.head.translateAndRotate(pose);
        return pose.last().pose();
    }

    private static ItemStack helmet() {
        return new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get());
    }

    private static HumanoidRenderState state(ItemStack head) {
        var state = new HumanoidRenderState();
        state.headEquipment = head;
        state.outlineColor = OUTLINE;
        return state;
    }

    /** The layer on vanilla's adult armor models, recording what it submits. */
    private static final class Layer {
        final HumanoidModel<HumanoidRenderState> head = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F))
                .map(mesh -> new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(mesh, 64, 32).bakeRoot())).head();
        final ModelPart horns = HelmetHorns.createLayer().bakeRoot();
        final HelmetHornLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> layer =
                new HelmetHornLayer<>(() -> this.head, this.head, this.horns);

        List<Submit> submit(HumanoidRenderState state) {
            return ArmorPieceSubmits.of(this.layer, state);
        }
    }
}
