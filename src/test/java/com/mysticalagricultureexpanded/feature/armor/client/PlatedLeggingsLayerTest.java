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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.ArmorPieceSubmits.LIGHT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the reshaped leggings' layer draws, and where: on the worn Awakened Supremium leggings only, following the body
 * and legs, the waist left out under the reshaped chestplate.
 */
@ExtendWith(DetailedArmorOn.class)
class PlatedLeggingsLayerTest {
    private static final int OUTLINE = 0x123456;

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void drawsTheWaistAndBothLegsOnTheAwakenedSupremiumLeggings() {
        var layer = new Layer();
        var submits = layer.submit(state(leggings(), ItemStack.EMPTY));
        assertEquals(List.of(layer.part(PlatedLeggings.WAIST), layer.part(PlatedLeggings.RIGHT_LEG), layer.part(PlatedLeggings.LEFT_LEG)),
                submits.stream().map(Submit::part).toList());
        for (var submit : submits) {
            // as the armor layer draws the armor
            assertEquals(1, submit.order());
            assertEquals(RenderTypes.armorCutoutNoCull(PlatedLeggings.TEXTURE), submit.type());
            assertEquals(LIGHT, submit.light());
            assertEquals(OverlayTexture.NO_OVERLAY, submit.overlay());
            assertEquals(OUTLINE, submit.outline());
        }
    }

    @Test
    void leavesTheWaistOutOnlyUnderTheReshapedChestplate() {
        var layer = new Layer();
        var legs = List.of(layer.part(PlatedLeggings.RIGHT_LEG), layer.part(PlatedLeggings.LEFT_LEG));
        var reshaped = state(leggings(), ChainmailChestplateLayerTest.chestplate());
        // its hem covers the hips
        assertEquals(legs, layer.submit(reshaped).stream().map(Submit::part).toList());
        // MA's chestplate, or the reshaped one turned off, is drawn as in MA, the waist inside it
        TestConfig.with(ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, false, () -> assertEquals(3, layer.submit(reshaped).size()));
        assertEquals(3, layer.submit(state(leggings(), new ItemStack(ModItems.SUPREMIUM_CHESTPLATE.get()))).size());
        assertEquals(3, layer.submit(state(leggings(), new ItemStack(Items.DIAMOND_CHESTPLATE))).size());
    }

    @Test
    void drawsTheGlintAfterwardsWhenTheLeggingsHaveOne() {
        var stack = leggings();
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        // the chestplate's glint doesn't count
        var chest = ChainmailChestplateLayerTest.chestplate();
        chest.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        var submits = new Layer().submit(state(stack, ItemStack.EMPTY));
        assertEquals(List.of(1, 2, 1, 2, 1, 2), submits.stream().map(Submit::order).toList());
        for (int i = 0; i < 6; i += 2) {
            assertEquals(RenderTypes.armorEntityGlint(), submits.get(i + 1).type());
            assertSame(submits.get(i).part(), submits.get(i + 1).part());
        }
        TestConfig.with(ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, false,
                () -> assertEquals(List.of(1, 1, 1), new Layer().submit(state(leggings(), chest)).stream().map(Submit::order).toList()));
    }

    @Test
    void drawsNothingWhenTurnedOff() {
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertEquals(0, new Layer().submit(state(leggings(), ItemStack.EMPTY)).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS, false, () -> assertEquals(0, new Layer().submit(state(leggings(), ItemStack.EMPTY)).size()));
        for (var other : List.of(ModConfigs.DETAILED_ARMOR_HORNS, ModConfigs.DETAILED_ARMOR_SHOULDER_PLATES, ModConfigs.DETAILED_ARMOR_RINGED_HELMET,
                ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, ModConfigs.DETAILED_ARMOR_RINGED_BOOTS))
            TestConfig.with(other, false, () -> assertEquals(3, new Layer().submit(state(leggings(), ItemStack.EMPTY)).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS, false, () -> assertTrue(ModConfigs.awakenedSupremiumHorns()
                && ModConfigs.awakenedSupremiumShoulderPlates() && ModConfigs.awakenedSupremiumRingedHelmet()
                && ModConfigs.awakenedSupremiumChainmailChestplate() && ModConfigs.awakenedSupremiumRingedBoots()));
    }

    @Test
    void drawsNothingOnOtherLeggingsOrBabies() {
        var layer = new Layer();
        assertEquals(0, layer.submit(state(ItemStack.EMPTY, ItemStack.EMPTY)).size());
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.SUPREMIUM_LEGGINGS.get()), ItemStack.EMPTY)).size());
        assertEquals(0, layer.submit(state(new ItemStack(Items.DIAMOND_LEGGINGS), ItemStack.EMPTY)).size());
        // worn elsewhere: the asset is the leggings', but not on the legs
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()), ItemStack.EMPTY)).size());
        var baby = state(leggings(), ItemStack.EMPTY);
        baby.isBaby = true;
        assertEquals(0, layer.submit(baby).size());
    }

    @Test
    void theLeggingsFollowTheBodyAndLegsAsTheWearerMoves() {
        var layer = new Layer();
        var crouching = state(leggings(), ItemStack.EMPTY);
        crouching.isCrouching = true;
        var walking = state(leggings(), ItemStack.EMPTY);
        walking.walkAnimationPos = 1.0F;
        walking.walkAnimationSpeed = 1.0F;
        var standing = state(leggings(), ItemStack.EMPTY);
        for (var state : List.of(crouching, walking, standing)) {
            // posed by the state drawn, not whatever the leggings model was last posed for
            layer.legs.setupAnim(state == standing ? crouching : standing);
            var submits = layer.submit(state);
            var expected = new Layer();
            expected.legs.setupAnim(state);
            assertEquals(pose(expected.legs, expected.legs.body), submits.get(0).pose());
            assertEquals(pose(expected.legs, expected.legs.rightLeg), submits.get(1).pose());
            assertEquals(pose(expected.legs, expected.legs.leftLeg), submits.get(2).pose());
        }
        var stood = layer.submit(standing);
        var crouched = layer.submit(crouching);
        var walked = layer.submit(walking);
        assertTrue(!crouched.get(0).pose().equals(stood.get(0).pose(), 1e-4F));
        assertTrue(!walked.get(1).pose().equals(stood.get(1).pose(), 1e-4F));
        assertTrue(!walked.get(2).pose().equals(stood.get(2).pose(), 1e-4F));
    }

    private static Matrix4f pose(HumanoidModel<?> legs, ModelPart part) {
        var pose = new PoseStack();
        legs.root().translateAndRotate(pose);
        part.translateAndRotate(pose);
        return pose.last().pose();
    }

    static ItemStack leggings() {
        return new ItemStack(ModItems.AWAKENED_SUPREMIUM_LEGGINGS.get());
    }

    private static HumanoidRenderState state(ItemStack legs, ItemStack chest) {
        var state = new HumanoidRenderState();
        state.legsEquipment = legs;
        state.chestEquipment = chest;
        state.outlineColor = OUTLINE;
        return state;
    }

    /** The layer on vanilla's adult armor models, recording what it submits. */
    private static final class Layer {
        final HumanoidModel<HumanoidRenderState> legs = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F))
                .map(mesh -> new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(mesh, 64, 32).bakeRoot())).legs();
        final ModelPart leggings = PlatedLeggings.createLayer().bakeRoot();
        final PlatedLeggingsLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> layer =
                new PlatedLeggingsLayer<>(() -> this.legs, this.legs, this.leggings);

        ModelPart part(String name) {
            return this.leggings.getChild(name);
        }

        List<Submit> submit(HumanoidRenderState state) {
            return ArmorPieceSubmits.of(this.layer, state);
        }
    }
}
