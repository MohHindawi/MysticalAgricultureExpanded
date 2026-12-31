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

/** What the reshaped chestplate's layer draws, and where: on the worn Awakened Supremium chestplate only, following the body and arms. */
@ExtendWith(DetailedArmorOn.class)
class ChainmailChestplateLayerTest {
    private static final int OUTLINE = 0x123456;

    @BeforeAll
    static void setUp() {
        TestItems.bind();
    }

    @Test
    void drawsTheBodyAndBothArmsOnTheAwakenedSupremiumChestplate() {
        var layer = new Layer();
        var submits = layer.submit(state(chestplate()));
        assertEquals(List.of(layer.part(ChainmailChestplate.BODY), layer.part(ChainmailChestplate.RIGHT_ARM), layer.part(ChainmailChestplate.LEFT_ARM)),
                submits.stream().map(Submit::part).toList());
        for (var submit : submits) {
            // as the armor layer draws the armor
            assertEquals(1, submit.order());
            assertEquals(RenderTypes.armorCutoutNoCull(ChainmailChestplate.TEXTURE), submit.type());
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
        assertEquals(List.of(1, 2, 1, 2, 1, 2), submits.stream().map(Submit::order).toList());
        for (int i = 0; i < 6; i += 2) {
            assertEquals(RenderTypes.armorEntityGlint(), submits.get(i + 1).type());
            assertSame(submits.get(i).part(), submits.get(i + 1).part());
        }
    }

    @Test
    void drawsNothingWhenTurnedOff() {
        TestConfig.with(ModConfigs.DETAILED_ARMOR_ENABLED, false, () -> assertEquals(0, new Layer().submit(state(chestplate())).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, false, () -> assertEquals(0, new Layer().submit(state(chestplate())).size()));
        for (var other : List.of(ModConfigs.DETAILED_ARMOR_HORNS, ModConfigs.DETAILED_ARMOR_SHOULDER_PLATES, ModConfigs.DETAILED_ARMOR_RINGED_HELMET,
                ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS, ModConfigs.DETAILED_ARMOR_RINGED_BOOTS))
            TestConfig.with(other, false, () -> assertEquals(3, new Layer().submit(state(chestplate())).size()));
        TestConfig.with(ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE, false, () -> assertTrue(ModConfigs.awakenedSupremiumHorns()
                && ModConfigs.awakenedSupremiumShoulderPlates() && ModConfigs.awakenedSupremiumRingedHelmet()
                && ModConfigs.awakenedSupremiumPlatedLeggings() && ModConfigs.awakenedSupremiumRingedBoots()));
    }

    @Test
    void drawsNothingOnOtherChestplatesOrBabies() {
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
    void theChestplateFollowsTheBodyAndArmsAsTheWearerMoves() {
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
            assertEquals(pose(expected.chest, expected.chest.body), submits.get(0).pose());
            assertEquals(pose(expected.chest, expected.chest.rightArm), submits.get(1).pose());
            assertEquals(pose(expected.chest, expected.chest.leftArm), submits.get(2).pose());
        }
        var stood = layer.submit(standing);
        var crouched = layer.submit(crouching);
        assertTrue(!crouched.get(0).pose().equals(stood.get(0).pose(), 1e-4F));
        assertTrue(!layer.submit(swinging).get(1).pose().equals(stood.get(1).pose(), 1e-4F));
    }

    private static Matrix4f pose(HumanoidModel<?> chest, ModelPart part) {
        var pose = new PoseStack();
        chest.root().translateAndRotate(pose);
        part.translateAndRotate(pose);
        return pose.last().pose();
    }

    static ItemStack chestplate() {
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
        final ModelPart chestplate = ChainmailChestplate.createLayer().bakeRoot();
        final ChainmailChestplateLayer<HumanoidRenderState, HumanoidModel<HumanoidRenderState>> layer =
                new ChainmailChestplateLayer<>(() -> this.chest, this.chest, this.chestplate);

        ModelPart part(String name) {
            return this.chestplate.getChild(name);
        }

        List<Submit> submit(HumanoidRenderState state) {
            return ArmorPieceSubmits.of(this.layer, state);
        }
    }
}
