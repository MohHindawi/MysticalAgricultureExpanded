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

/** What the reshaped boots' layer draws, and where: on the worn Awakened Supremium boots only, following the legs. */
@ExtendWith(DetailedArmorOn.class)
class RingedBootsLayerTest {
    private static final int OUTLINE = 0x123456;

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void drawsBothBootsOnTheAwakenedSupremiumBoots() {
        var layer = new Layer();
        var submits = layer.submit(state(boots()));
        assertEquals(List.of(layer.part(RingedBoots.RIGHT_BOOT), layer.part(RingedBoots.LEFT_BOOT)), submits.stream().map(Submit::part).toList());
        for (var submit : submits) {
            // as the armor layer draws the armor
            assertEquals(1, submit.order());
            assertEquals(RenderTypes.armorCutoutNoCull(RingedBoots.TEXTURE), submit.type());
            assertEquals(LIGHT, submit.light());
            assertEquals(OverlayTexture.NO_OVERLAY, submit.overlay());
            assertEquals(OUTLINE, submit.outline());
        }
    }

    @Test
    void drawsTheGlintAfterwardsWhenTheBootsHaveOne() {
        var stack = boots();
        stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        var submits = new Layer().submit(state(stack));
        assertEquals(List.of(1, 2, 1, 2), submits.stream().map(Submit::order).toList());
        for (int i = 0; i < 4; i += 2) {
            assertEquals(RenderTypes.armorEntityGlint(), submits.get(i + 1).type());
            assertSame(submits.get(i).part(), submits.get(i + 1).part());
        }
        // the leggings' glint doesn't count
        var state = state(boots());
        state.legsEquipment = PlatedLeggingsLayerTest.leggings();
        state.legsEquipment.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        assertEquals(List.of(1, 1), new Layer().submit(state).stream().map(Submit::order).toList());
    }

    @Test
    void drawsNothingWhenTurnedOff() {
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertEquals(0, new Layer().submit(state(boots())).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_BOOTS, false, () -> assertEquals(0, new Layer().submit(state(boots())).size()));
        // and each of the other switches leaves it alone, as its switch leaves them
        for (var other : List.of(ModConfigs.DETAILED_ARMOR_HORNS, ModConfigs.DETAILED_ARMOR_SHOULDER_PLATES, ModConfigs.DETAILED_ARMOR_RINGED_HELMET,
                ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS))
            TestConfig.with(other, false, () -> assertEquals(2, new Layer().submit(state(boots())).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_RINGED_BOOTS, false, () -> assertTrue(ModConfigs.awakenedSupremiumHorns()
                && ModConfigs.awakenedSupremiumShoulderPlates() && ModConfigs.awakenedSupremiumRingedHelmet()
                && ModConfigs.awakenedSupremiumChainmailChestplate() && ModConfigs.awakenedSupremiumPlatedLeggings()));
    }

    @Test
    void drawsNothingOnOtherBootsOrBabies() {
        var layer = new Layer();
        assertEquals(0, layer.submit(state(ItemStack.EMPTY)).size());
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.SUPREMIUM_BOOTS.get()))).size());
        assertEquals(0, layer.submit(state(new ItemStack(Items.DIAMOND_BOOTS))).size());
        // worn elsewhere: the asset is the boots', but not on the feet
        assertEquals(0, layer.submit(state(new ItemStack(ModItems.AWAKENED_SUPREMIUM_HELMET.get()))).size());
        assertEquals(0, layer.submit(state(PlatedLeggingsLayerTest.leggings())).size());
        var baby = state(boots());
        baby.isBaby = true;
        assertEquals(0, layer.submit(baby).size());
    }

    @Test
    void theBootsFollowTheLegsAsTheWearerMoves() {
        var layer = new Layer();
        var crouching = state(boots());
        crouching.isCrouching = true;
        var walking = state(boots());
        walking.walkAnimationPos = 1.0F;
        walking.walkAnimationSpeed = 1.0F;
        var standing = state(boots());
        for (var state : List.of(crouching, walking, standing)) {
            // posed by the state drawn, not whatever the boots model was last posed for
            layer.feet.setupAnim(state == standing ? crouching : standing);
            var submits = layer.submit(state);
            var expected = new Layer();
            expected.feet.setupAnim(state);
            assertEquals(pose(expected.feet, expected.feet.rightLeg), submits.get(0).pose());
            assertEquals(pose(expected.feet, expected.feet.leftLeg), submits.get(1).pose());
        }
        var stood = layer.submit(standing);
        var crouched = layer.submit(crouching);
        var walked = layer.submit(walking);
        assertTrue(!crouched.get(0).pose().equals(stood.get(0).pose(), 1e-4F));
        assertTrue(!walked.get(0).pose().equals(stood.get(0).pose(), 1e-4F));
        assertTrue(!walked.get(1).pose().equals(stood.get(1).pose(), 1e-4F));
    }

    private static Matrix4f pose(HumanoidModel<?> feet, ModelPart part) {
        var pose = new PoseStack();
        feet.root().translateAndRotate(pose);
        part.translateAndRotate(pose);
        return pose.last().pose();
    }

    static ItemStack boots() {
        return new ItemStack(ModItems.AWAKENED_SUPREMIUM_BOOTS.get());
    }

    /** A wearer with these on its feet; whatever else it wears is in its other slots, or nothing. */
    private static HumanoidRenderState state(ItemStack feet) {
        var state = new HumanoidRenderState();
        state.feetEquipment = feet;
        state.outlineColor = OUTLINE;
        return state;
    }

    /** The layer on vanilla's adult armor models, recording what it submits. */
    private static final class Layer {
        final HumanoidModel<HumanoidRenderState> feet = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F))
                .map(mesh -> new HumanoidModel<HumanoidRenderState>(LayerDefinition.create(mesh, 64, 32).bakeRoot())).feet();
        final ModelPart boots = RingedBoots.createLayer().bakeRoot();
        final RingedBootsLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> layer =
                new RingedBootsLayer<>(() -> this.feet, this.feet, this.boots);

        ModelPart part(String name) {
            return this.boots.getChild(name);
        }

        List<Submit> submit(HumanoidRenderState state) {
            return ArmorPieceSubmits.of(this.layer, state);
        }
    }
}
