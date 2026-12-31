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
 * Draws the reshaped Awakened Supremium helmet on whatever wears it (see {@link ArmorPieceLayer}), in place of MA's,
 * which {@link ReshapedArmor} keeps the armor layer from drawing. It follows the head as the helmet does, posed by the
 * armor layer's head model, with its glint when the helmet has one. Not on babies or small armor stands, whose armor is
 * smaller, nor when {@link ModConfigs#awakenedSupremiumRingedHelmet()} is off: then MA's helmet is drawn.
 */
public final class RingedHelmetLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends ArmorPieceLayer<S, M> {
    private final HumanoidModel<S> head;
    private final ModelPart helmet;

    /**
     * @param head the armor layer's head model, which poses the head the helmet follows
     * @param helmet the baked {@link RingedHelmet#LAYER}
     */
    public RingedHelmetLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> head, ModelPart helmet) {
        super(parent);
        this.head = head;
        this.helmet = helmet.getChild(RingedHelmet.HELMET);
    }

    /** Adds the layer to every renderer with vanilla's armor layer. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        addTo(event, RingedHelmet.LAYER, (renderer, armor, helmet) -> new RingedHelmetLayer(renderer, (HumanoidModel) armor.head(), helmet));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's head model takes when it's drawn, the same for the same state
        this.head.setupAnim(state);
        submit(poseStack, collector, lightCoords, state, this.head, this.head.head, this.helmet, RingedHelmet.TEXTURE, state.headEquipment.hasFoil());
    }

    /** Whether the reshaped helmet shows on this wearer, in place of MA's. */
    static boolean shows(HumanoidRenderState state) {
        return !state.isBaby && shows(state.headEquipment);
    }

    /** Whether the reshaped helmet shows on a grown wearer with this on its head. */
    static boolean shows(ItemStack helmet) {
        return ModConfigs.awakenedSupremiumRingedHelmet() && isAwakenedSupremium(helmet, EquipmentSlot.HEAD);
    }
}
