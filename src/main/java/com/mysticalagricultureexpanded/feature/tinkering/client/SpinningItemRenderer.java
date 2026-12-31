package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/**
 * Draws a {@link SpinningItemRenderState}: the item in 3D, as it looks in the world, turned about its upright axis.
 * It's drawn afresh every frame, since it turns.
 */
public final class SpinningItemRenderer extends PictureInPictureRenderer<SpinningItemRenderState> {
    private static final int FULL_BRIGHT = 15728880;

    private final ItemStackRenderState item = new ItemStackRenderState();

    public SpinningItemRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    public Class<SpinningItemRenderState> getRenderStateClass() {
        return SpinningItemRenderState.class;
    }

    @Override
    protected void renderToTexture(SpinningItemRenderState state, PoseStack pose) {
        var minecraft = Minecraft.getInstance();
        minecraft.getItemModelResolver().updateForTopItem(this.item, state.stack(), ItemDisplayContext.NONE, minecraft.level, null, 0);
        pose.scale(1.0F, -1.0F, -1.0F);
        pose.mulPose(Axis.YP.rotationDegrees(state.angle()));
        minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        var features = minecraft.gameRenderer.getFeatureRenderDispatcher();
        this.item.submit(pose, features.getSubmitNodeStorage(), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        features.renderAllFeatures();
    }

    /** The middle of the square, as the item's model is centred on its middle. */
    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "mysticalagricultureexpanded_spinning_item";
    }
}
