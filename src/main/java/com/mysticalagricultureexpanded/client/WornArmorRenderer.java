package com.mysticalagricultureexpanded.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * Draws a {@link WornArmorRenderState}: an armor stand, arms out and without its base plate, wearing the piece and
 * turned about its upright axis, as {@link net.minecraft.client.gui.screens.inventory.InventoryScreen} draws the
 * player. The stand is the client's own, never added to the world. It's drawn afresh every frame, since it turns.
 */
public final class WornArmorRenderer extends PictureInPictureRenderer<WornArmorRenderState> {
    private static final int FULL_BRIGHT = 15728880;

    private @Nullable ArmorStand stand;

    public WornArmorRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    public Class<WornArmorRenderState> getRenderStateClass() {
        return WornArmorRenderState.class;
    }

    @Override
    protected void renderToTexture(WornArmorRenderState state, PoseStack pose) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null)
            return;
        var stand = this.stand(minecraft.level, state.stack(), state.slot());
        var dispatcher = minecraft.getEntityRenderDispatcher();
        var entity = dispatcher.getRenderer(stand).createRenderState(stand, 1.0F);
        entity.shadowPieces.clear();
        entity.outlineColor = 0;
        entity.nameTag = null;
        entity.lightCoords = FULL_BRIGHT;
        if (entity instanceof LivingEntityRenderState living) {
            living.bodyRot = 180.0F + state.angle();
            living.yRot = 0.0F;
            living.xRot = 0.0F;
        }

        minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        pose.translate(0.0F, entity.boundingBoxHeight / 2.0F, 0.0F);
        pose.mulPose(new Quaternionf().rotateZ((float) Math.PI));
        var camera = new CameraRenderState();
        camera.orientation = new Quaternionf().rotateY((float) Math.PI);
        var features = minecraft.gameRenderer.getFeatureRenderDispatcher();
        dispatcher.submit(entity, camera, 0.0, 0.0, 0.0, pose, features.getSubmitNodeStorage());
        features.renderAllFeatures();
    }

    /** The stand, made once per world, wearing this piece and nothing else. */
    private ArmorStand stand(Level level, ItemStack stack, EquipmentSlot slot) {
        if (this.stand == null || this.stand.level() != level) {
            this.stand = new ArmorStand(EntityType.ARMOR_STAND, level);
            this.stand.setShowArms(true);
            this.stand.setNoBasePlate(true);
        }
        for (var each : EquipmentSlot.values()) {
            var wanted = each == slot ? stack : ItemStack.EMPTY;
            if (!ItemStack.matches(this.stand.getItemBySlot(each), wanted))
                this.stand.setItemSlot(each, wanted.copy());
        }
        return this.stand;
    }

    /** The middle of the box, as the stand is centred on its middle. */
    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "mysticalagricultureexpanded_worn_armor";
    }
}
