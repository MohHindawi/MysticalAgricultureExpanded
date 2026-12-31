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
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Draws the reshaped Awakened Supremium chestplate on whatever wears it (see {@link ArmorPieceLayer}), in place of
 * MA's, which {@link ReshapedArmor} keeps the armor layer from drawing. Its body follows the body and each arm its arm,
 * as the chestplate's own pieces do, posed by the armor layer's chest model, with its glint when the chestplate has
 * one. Not on babies or small armor stands, whose armor is smaller, nor when
 * {@link ModConfigs#awakenedSupremiumChainmailChestplate()} is off: then MA's chestplate is drawn.
 */
public final class ChainmailChestplateLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends ArmorPieceLayer<S, M> {
    private final HumanoidModel<S> chest;
    private final ModelPart body;
    private final ModelPart right;
    private final ModelPart left;

    /**
     * @param chest the armor layer's chest model, which poses the body and arms the chestplate follows
     * @param chestplate the baked {@link ChainmailChestplate#LAYER}
     */
    public ChainmailChestplateLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> chest, ModelPart chestplate) {
        super(parent);
        this.chest = chest;
        this.body = chestplate.getChild(ChainmailChestplate.BODY);
        this.right = chestplate.getChild(ChainmailChestplate.RIGHT_ARM);
        this.left = chestplate.getChild(ChainmailChestplate.LEFT_ARM);
    }

    /** Adds the layer to every renderer with vanilla's armor layer. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        addTo(event, ChainmailChestplate.LAYER, (renderer, armor, chestplate) -> new ChainmailChestplateLayer(renderer, (HumanoidModel) armor.chest(), chestplate));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's chest model takes when it's drawn, the same for the same state
        this.chest.setupAnim(state);
        boolean foil = state.chestEquipment.hasFoil();
        submit(poseStack, collector, lightCoords, state, this.chest, this.chest.body, this.body, ChainmailChestplate.TEXTURE, foil);
        submit(poseStack, collector, lightCoords, state, this.chest, this.chest.rightArm, this.right, ChainmailChestplate.TEXTURE, foil);
        submit(poseStack, collector, lightCoords, state, this.chest, this.chest.leftArm, this.left, ChainmailChestplate.TEXTURE, foil);
    }

    /** Whether the reshaped chestplate shows on this wearer, in place of MA's. */
    static boolean shows(HumanoidRenderState state) {
        return ModConfigs.awakenedSupremiumChainmailChestplate() && !state.isBaby && isAwakenedSupremium(state.chestEquipment, EquipmentSlot.CHEST);
    }
}
