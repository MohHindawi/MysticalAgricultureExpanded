package com.mysticalagricultureexpanded.feature.armor.client;

import com.blakebr0.mysticalagriculture.client.ModEquipmentAssets;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mysticalagricultureexpanded.feature.armor.mixin.client.HumanoidArmorLayerAccessor;
import com.mysticalagricultureexpanded.feature.armor.mixin.client.LivingEntityRendererAccessor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/**
 * A layer drawing pieces this mod adds to worn armor, on whatever wears it: players, mannequins, armor stands and mobs,
 * every renderer with vanilla's armor layer. Each piece follows a joint of one of the armor layer's own models, as the
 * armor there does, so it moves with a zombie's raised arms or an armor stand's pose.
 */
abstract class ArmorPieceLayer<S extends HumanoidRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    /** Makes a renderer's layer from its armor layer's models and the baked pieces. */
    @FunctionalInterface
    interface Factory {
        RenderLayer<?, ?> create(LivingEntityRenderer<?, ?, ?> renderer, ArmorModelSet<?> armor, ModelPart pieces);
    }

    protected ArmorPieceLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    /** Adds a layer made by {@code factory}, with the baked {@code pieces}, to every renderer with vanilla's armor layer. */
    static void addTo(EntityRenderersEvent.AddLayers event, ModelLayerLocation pieces, Factory factory) {
        var baked = event.getEntityModels().bakeLayer(pieces);
        for (var type : event.getEntityTypes())
            addTo((EntityRenderer<?, ?>) event.getRenderer(type), baked, factory);
        for (var skin : event.getSkins()) {
            addTo(event.getPlayerRenderer(skin), baked, factory);
            addTo(event.getMannequinRenderer(skin), baked, factory);
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static void addTo(@Nullable EntityRenderer<?, ?> renderer, ModelPart baked, Factory factory) {
        if (!(renderer instanceof LivingEntityRenderer living))
            return;
        for (var layer : ((LivingEntityRendererAccessor) living).mysticalagricultureexpanded$getLayers())
            if (layer instanceof HumanoidArmorLayer<?, ?, ?> armor) {
                living.addLayer(factory.create(living, ((HumanoidArmorLayerAccessor) armor).mysticalagricultureexpanded$getModelSet(), baked));
                return;
            }
    }

    /**
     * Draws {@code piece} in {@code joint}'s space, {@code joint} being part of {@code model} as the armor layer last
     * posed it, as the armor layer draws the armor: at order 1, then its glint at 2 when {@code foil}.
     */
    protected static void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, HumanoidRenderState state,
                                 HumanoidModel<?> model, ModelPart joint, ModelPart piece, Identifier texture, boolean foil) {
        poseStack.pushPose();
        model.root().translateAndRotate(poseStack);
        joint.translateAndRotate(poseStack);
        collector.order(1).submitModelPart(piece, poseStack, RenderTypes.armorCutoutNoCull(texture), lightCoords,
                OverlayTexture.NO_OVERLAY, null, false, false, -1, null, state.outlineColor);
        if (foil)
            collector.order(2).submitModelPart(piece, poseStack, RenderTypes.armorEntityGlint(), lightCoords, OverlayTexture.NO_OVERLAY,
                    null, false, false, -1, null, state.outlineColor);
        poseStack.popPose();
    }

    /** Whether a stack is worn in {@code slot} as Awakened Supremium armor, as MA's piece for that slot is. */
    static boolean isAwakenedSupremium(ItemStack stack, EquipmentSlot slot) {
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == slot
                && equippable.assetId().filter(ModEquipmentAssets.AWAKENED_SUPREMIUM::equals).isPresent();
    }
}
