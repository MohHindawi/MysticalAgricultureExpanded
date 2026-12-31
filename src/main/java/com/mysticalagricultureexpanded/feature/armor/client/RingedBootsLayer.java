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
 * Draws the reshaped Awakened Supremium boots on whatever wears them (see {@link ArmorPieceLayer}), in place of MA's,
 * which {@link ReshapedArmor} keeps the armor layer from drawing. Each boot follows its leg, as the boots' own pieces
 * do, posed by the armor layer's boots model, with their glint when the boots have one. Not on babies or small armor
 * stands, whose armor is smaller, nor when {@link ModConfigs#awakenedSupremiumRingedBoots()} is off: then MA's boots are
 * drawn.
 */
public final class RingedBootsLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends ArmorPieceLayer<S, M> {
    private final HumanoidModel<S> feet;
    private final ModelPart right;
    private final ModelPart left;

    /**
     * @param feet the armor layer's boots model, which poses the legs the boots follow
     * @param boots the baked {@link RingedBoots#LAYER}
     */
    public RingedBootsLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> feet, ModelPart boots) {
        super(parent);
        this.feet = feet;
        this.right = boots.getChild(RingedBoots.RIGHT_BOOT);
        this.left = boots.getChild(RingedBoots.LEFT_BOOT);
    }

    /** Adds the layer to every renderer with vanilla's armor layer. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        addTo(event, RingedBoots.LAYER, (renderer, armor, boots) -> new RingedBootsLayer(renderer, (HumanoidModel) armor.feet(), boots));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's boots model takes when it's drawn, the same for the same state
        this.feet.setupAnim(state);
        boolean foil = state.feetEquipment.hasFoil();
        submit(poseStack, collector, lightCoords, state, this.feet, this.feet.rightLeg, this.right, RingedBoots.TEXTURE, foil);
        submit(poseStack, collector, lightCoords, state, this.feet, this.feet.leftLeg, this.left, RingedBoots.TEXTURE, foil);
    }

    /** Whether the reshaped boots show on this wearer, in place of MA's. */
    static boolean shows(HumanoidRenderState state) {
        return !state.isBaby && shows(state.feetEquipment);
    }

    /** Whether the reshaped boots show on a grown wearer with these on its feet. */
    static boolean shows(ItemStack boots) {
        return ModConfigs.awakenedSupremiumRingedBoots() && isAwakenedSupremium(boots, EquipmentSlot.FEET);
    }
}
