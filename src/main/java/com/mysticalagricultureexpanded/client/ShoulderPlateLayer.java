package com.mysticalagricultureexpanded.client;

import com.blakebr0.mysticalagriculture.client.ModEquipmentAssets;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.mixin.client.HumanoidArmorLayerAccessor;
import com.mysticalagricultureexpanded.mixin.client.LivingEntityRendererAccessor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/**
 * Draws the Awakened Supremium chestplate's shoulder plates on whatever wears it: players, mannequins, armor stands and
 * mobs, every renderer with vanilla's armor layer. Each plate follows its arm as the chestplate's own arm armor does,
 * posed by the armor layer's chest model, so it moves with a zombie's raised arms or an armor stand's pose. Drawn
 * after the armor, with its glint when the chestplate has one. Not on babies or small armor stands, whose armor is
 * smaller, nor when {@link ModConfigs#awakenedSupremiumShoulderPlates()} is off: then the chestplate looks as in MA.
 */
public final class ShoulderPlateLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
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
    public static void addTo(EntityRenderersEvent.AddLayers event) {
        var plates = event.getEntityModels().bakeLayer(ShoulderPlates.LAYER);
        for (var type : event.getEntityTypes())
            addTo((EntityRenderer<?, ?>) event.getRenderer(type), plates);
        for (var skin : event.getSkins()) {
            addTo(event.getPlayerRenderer(skin), plates);
            addTo(event.getMannequinRenderer(skin), plates);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void addTo(@Nullable EntityRenderer<?, ?> renderer, ModelPart plates) {
        if (!(renderer instanceof LivingEntityRenderer living))
            return;
        for (var layer : ((LivingEntityRendererAccessor) living).mysticalagricultureexpanded$getLayers())
            if (layer instanceof HumanoidArmorLayer<?, ?, ?> armor) {
                var chest = ((HumanoidArmorLayerAccessor) armor).mysticalagricultureexpanded$getModelSet().chest();
                living.addLayer(new ShoulderPlateLayer(living, (HumanoidModel) chest, plates));
                return;
            }
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        if (!shows(state))
            return;
        // the pose the armor layer's chest model takes when it's drawn, the same for the same state
        this.chest.setupAnim(state);
        boolean foil = state.chestEquipment.hasFoil();
        this.submit(poseStack, collector, lightCoords, state, this.chest.rightArm, this.right, foil);
        this.submit(poseStack, collector, lightCoords, state, this.chest.leftArm, this.left, foil);
    }

    private void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, S state, ModelPart arm, ModelPart plate, boolean foil) {
        poseStack.pushPose();
        this.chest.root().translateAndRotate(poseStack);
        arm.translateAndRotate(poseStack);
        // orders as the armor layer's: the armor at 1, its glint after
        collector.order(1).submitModelPart(plate, poseStack, RenderTypes.armorCutoutNoCull(ShoulderPlates.TEXTURE), lightCoords,
                OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
        if (foil)
            collector.order(2).submitModelPart(plate, poseStack, RenderTypes.armorEntityGlint(), lightCoords, OverlayTexture.NO_OVERLAY,
                    null, false, false, -1, null, state.outlineColor);
        poseStack.popPose();
    }

    /** Whether the plates show on this wearer. */
    static boolean shows(HumanoidRenderState state) {
        return ModConfigs.awakenedSupremiumShoulderPlates() && !state.isBaby && isAwakenedSupremiumChestplate(state.chestEquipment);
    }

    /** Whether a stack is worn on the chest as Awakened Supremium armor, as MA's chestplate is. */
    static boolean isAwakenedSupremiumChestplate(ItemStack stack) {
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == EquipmentSlot.CHEST
                && equippable.assetId().filter(ModEquipmentAssets.AWAKENED_SUPREMIUM::equals).isPresent();
    }
}
