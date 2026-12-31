package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlock;
import com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import static com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity.AUGMENT_SLOTS;
import static com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity.EQUIPMENT;
import static com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity.FIRST_AUGMENT;
import static com.mysticalagricultureexpanded.feature.tinkering.AugmentingTableBlockEntity.SIZE;

/**
 * Lays the Augmenting Table's equipment and the augments on it flat on its top, laid out by {@link AugmentingTableTop},
 * as if it were being taken apart or put together there.
 */
public class AugmentingTableRenderer implements BlockEntityRenderer<AugmentingTableBlockEntity, AugmentingTableRenderer.State> {
    private final ItemModelResolver itemModelResolver;

    public AugmentingTableRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    public static class State extends BlockEntityRenderState {
        Direction facing = Direction.NORTH;
        final ItemStackRenderState[] items = { new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState() };
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AugmentingTableBlockEntity table, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(table, state, partialTicks, cameraPosition, breakProgress);
        state.facing = table.getBlockState().getValue(AugmentingTableBlock.FACING);
        int seed = HashCommon.long2int(state.blockPos.asLong());
        var stacks = table.getInventory().getStacks();
        for (int slot = 0; slot < SIZE; slot++)
            this.itemModelResolver.updateForTopItem(state.items[slot], stacks.get(slot), ItemDisplayContext.FIXED, table.getLevel(), null, seed + slot);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        submit(state, EQUIPMENT, AugmentingTableTop.equipment(state.facing), pose, collector);
        for (int augment = 0; augment < AUGMENT_SLOTS; augment++)
            submit(state, FIRST_AUGMENT + augment, AugmentingTableTop.augment(state.facing, augment), pose, collector);
    }

    private static void submit(State state, int slot, AugmentingTableTop.Placement placement, PoseStack pose, SubmitNodeCollector collector) {
        var item = state.items[slot];
        if (item.isEmpty())
            return;
        pose.pushPose();
        pose.translate(placement.x(), placement.y(), placement.z());
        pose.mulPose(Axis.YP.rotationDegrees(placement.yRotation()));
        pose.mulPose(Axis.XP.rotationDegrees(90));
        pose.scale(placement.scale(), placement.scale(), placement.scale());
        item.submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }
}
