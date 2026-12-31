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
 * Draws the Awakened Supremium chestplate's shoulder plates on whatever wears it (see {@link ArmorPieceLayer}). Each
 * plate follows its arm as the chestplate's own arm armor does, posed by the armor layer's chest model. Drawn after the
 * armor, with its glint when the chestplate has one. Not on babies or small armor stands, whose armor is smaller, nor
 * when {@link ModConfigs#awakenedSupremiumShoulderPlates()} is off: then the chestplate looks as in MA.
 */
public final class ShoulderPlateLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends ArmorPieceLayer<S, M> {
    private final HumanoidModel<S> chest;
    private final ModelPart right;
    private final ModelPart left;

    /**
     * @param chest the armor layer's chest model, which poses the arms the plates follow
     * @param plates the baked {@link ShoulderPlates#LAYER}
     */
    public ShoulderPlateLayer(RenderLayerParent<S, M> parent, HumanoidModel<S> chest, ModelPart plates) {
        super(parent);
        this.chest = chest;
        this.right = plates.getChild(ShoulderPlates.RIGHT);
        this.left = plates.getChild(ShoulderPlates.LEFT);
    }

    /** Adds the layer to every renderer with vanilla's armor layer. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        addTo(event, ShoulderPlates.LAYER, (renderer, armor, plates) -> new ShoulderPlateLayer(renderer, (HumanoidModel) armor.chest(), plates));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's chest model takes when it's drawn, the same for the same state
        this.chest.setupAnim(state);
        boolean foil = state.chestEquipment.hasFoil();
        submit(poseStack, collector, lightCoords, state, this.chest, this.chest.rightArm, this.right, ShoulderPlates.TEXTURE, foil);
        submit(poseStack, collector, lightCoords, state, this.chest, this.chest.leftArm, this.left, ShoulderPlates.TEXTURE, foil);
    }

    /** Whether the plates show on this wearer. */
    static boolean shows(HumanoidRenderState state) {
        return !state.isBaby && shows(state.chestEquipment);
    }

    /** Whether the plates show on a grown wearer with this on its chest. */
    static boolean shows(ItemStack chestplate) {
        return ModConfigs.awakenedSupremiumShoulderPlates() && isAwakenedSupremium(chestplate, EquipmentSlot.CHEST);
    }
}
