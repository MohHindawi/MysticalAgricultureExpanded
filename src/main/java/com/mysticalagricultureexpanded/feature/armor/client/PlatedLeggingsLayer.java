package com.mysticalagricultureexpanded.feature.armor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Draws the reshaped Awakened Supremium leggings on whatever wears them (see {@link ArmorPieceLayer}), in place of
 * MA's, which {@link ReshapedArmor} keeps the armor layer from drawing. Each leg follows its leg and the waist the body,
 * as the leggings' own pieces do, posed by the armor layer's leggings model, with their glint when the leggings have
 * one. The waist is left out under the reshaped chestplate, whose hem covers it. Not on babies or small armor stands,
 * whose armor is smaller, nor when {@link ModConfigs#awakenedSupremiumPlatedLeggings()} is off: then MA's leggings are
 * drawn.
 */
public final class PlatedLeggingsLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends ArmorPieceLayer<S, M> {
    private final HumanoidModel<S> legs;
    private final ModelPart waist;
    private final ModelPart right;
    private final ModelPart left;

    /**
     * @param legs the armor layer's leggings model, which poses the body and legs the leggings follow
     * @param leggings the baked {@link PlatedLeggings#LAYER}
     */
    public PlatedLeggingsLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> legs, ModelPart leggings) {
        super(parent);
        this.legs = legs;
        this.waist = leggings.getChild(PlatedLeggings.WAIST);
        this.right = leggings.getChild(PlatedLeggings.RIGHT_LEG);
        this.left = leggings.getChild(PlatedLeggings.LEFT_LEG);
    }

    /** Adds the layer to every renderer with vanilla's armor layer. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        addTo(event, PlatedLeggings.LAYER, (renderer, armor, leggings) -> new PlatedLeggingsLayer(renderer, (HumanoidModel) armor.legs(), leggings));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's leggings model takes when it's drawn, the same for the same state
        this.legs.setupAnim(state);
        boolean foil = state.legsEquipment.hasFoil();
        if (!ChainmailChestplateLayer.shows(state))
            submit(poseStack, collector, lightCoords, state, this.legs, this.legs.body, this.waist, PlatedLeggings.TEXTURE, foil);
        submit(poseStack, collector, lightCoords, state, this.legs, this.legs.rightLeg, this.right, PlatedLeggings.TEXTURE, foil);
        submit(poseStack, collector, lightCoords, state, this.legs, this.legs.leftLeg, this.left, PlatedLeggings.TEXTURE, foil);
    }

    /** Whether the reshaped leggings show on this wearer, in place of MA's. */
    static boolean shows(HumanoidRenderState state) {
        return !state.isBaby && shows(state.legsEquipment);
    }

    /** Whether the reshaped leggings show on a grown wearer with these on its legs. */
    static boolean shows(ItemStack leggings) {
        return ModConfigs.awakenedSupremiumPlatedLeggings() && isAwakenedSupremium(leggings, EquipmentSlot.LEGS);
    }
}
