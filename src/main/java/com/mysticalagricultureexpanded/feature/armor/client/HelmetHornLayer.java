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
import net.minecraft.world.item.ItemStack;

/**
 * Draws the Awakened Supremium helmet's horns on whatever wears it (see {@link ArmorPieceLayer}), following the head as
 * the helmet does, posed by the armor layer's head model. Drawn after the armor, with its glint when the helmet has
 * one. Not on babies or small armor stands, whose armor is smaller, nor when {@link ModConfigs#awakenedSupremiumHorns()}
 * is off: then the helmet looks as in MA.
 */
public final class HelmetHornLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends ArmorPieceLayer<S, M> {
    private final HumanoidModel<S> head;
    private final ModelPart horns;

    /**
     * @param head the armor layer's head model, which poses the head the horns follow
     * @param horns the baked {@link HelmetHorns#LAYER}
     */
    public HelmetHornLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> head, ModelPart horns) {
        super(parent);
        this.head = head;
        this.horns = horns.getChild(HelmetHorns.HORNS);
    }

    /** Adds the layer to every renderer with vanilla's armor layer. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        addTo(event, HelmetHorns.LAYER, (renderer, armor, horns) -> new HelmetHornLayer(renderer, (HumanoidModel) armor.head(), horns));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's head model takes when it's drawn, the same for the same state
        this.head.setupAnim(state);
        submit(poseStack, collector, lightCoords, state, this.head, this.head.head, this.horns, HelmetHorns.TEXTURE, state.headEquipment.hasFoil());
    }

    /** Whether the horns show on this wearer. */
    static boolean shows(HumanoidRenderState state) {
        return !state.isBaby && shows(state.headEquipment);
    }

    /** Whether the horns show on a grown wearer with this on its head. */
    static boolean shows(ItemStack helmet) {
        return ModConfigs.awakenedSupremiumHorns() && isAwakenedSupremium(helmet, EquipmentSlot.HEAD);
    }
}
