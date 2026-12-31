package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Rotations;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * Draws a {@link WornArmorRenderState}: the piece as it looks worn, on an invisible armor stand so only the armor
 * shows, turned about its upright axis, as {@link net.minecraft.client.gui.screens.inventory.InventoryScreen} draws
 * the player. The stand is the client's own, never added to the world. It's drawn afresh every frame, since it turns.
 */
public final class WornArmorRenderer extends PictureInPictureRenderer<WornArmorRenderState> {
    private static final int FULL_BRIGHT = 15728880;
    private static final Rotations STRAIGHT = new Rotations(0.0F, 0.0F, 0.0F);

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
        entity.isInvisible = true; // only the armor shows, as on an invisible player
        if (entity instanceof LivingEntityRenderState living) {
            living.isInvisibleToPlayer = true; // not see-through, gone
            living.bodyRot = bodyRot(state.angle());
            living.yRot = 0.0F;
            living.xRot = 0.0F;
        }

        minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        pose.translate(0.0F, state.focus(), 0.0F);
        pose.mulPose(new Quaternionf().rotateZ((float) Math.PI));
        var camera = new CameraRenderState();
        camera.orientation = new Quaternionf().rotateY((float) Math.PI);
        var features = minecraft.gameRenderer.getFeatureRenderDispatcher();
        dispatcher.submit(entity, camera, 0.0, 0.0, 0.0, pose, features.getSubmitNodeStorage());
        features.renderAllFeatures();
    }

    /**
     * The stand's body rotation that turns it {@code angle} degrees the way {@link SpinningItemRenderer} turns an item:
     * the stand turns by 180 - bodyRot, so 180 + angle would turn it backwards.
     */
    static float bodyRot(float angle) {
        return 180.0F - angle;
    }

    /** The stand, made once per world, wearing this piece and nothing else. */
    private ArmorStand stand(Level level, ItemStack stack, EquipmentSlot slot) {
        if (this.stand == null || this.stand.level() != level) {
            this.stand = new ArmorStand(EntityType.ARMOR_STAND, level);
            this.stand.setShowArms(true);
            this.stand.setNoBasePlate(true);
            // stood straight, arms down, as a player stands
            this.stand.setLeftArmPose(STRAIGHT);
            this.stand.setRightArmPose(STRAIGHT);
            this.stand.setLeftLegPose(STRAIGHT);
            this.stand.setRightLegPose(STRAIGHT);
        }
        for (var each : EquipmentSlot.values()) {
            var wanted = each == slot ? stack : ItemStack.EMPTY;
            if (!ItemStack.matches(this.stand.getItemBySlot(each), wanted))
                this.stand.setItemSlot(each, wanted.copy());
        }
        return this.stand;
    }

    /** The middle of the box, where the focus goes. */
    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "mysticalagricultureexpanded_worn_armor";
    }
}
