package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

/**
 * The reshaped Awakened Supremium chestplate as a model: {@link #BODY}, to be drawn in the body's space, and
 * {@link #RIGHT_ARM} and {@link #LEFT_ARM}, each in its arm's (see {@link ChainmailChestplateLayer}). Built from
 * {@link ChainmailChestplateShape}. Its texture is painted at {@value ChainmailChestplateShape#TEXELS_PER_PIXEL} texels
 * a pixel; the model's texture size is in pixels, so its UVs fit it all the same.
 */
public final class ChainmailChestplate {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MysticalAgricultureExpanded.resource("awakened_supremium_chestplate"), "main");
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/entity/awakened_supremium_chestplate.png");
    public static final String BODY = "body";
    public static final String RIGHT_ARM = "right_arm";
    public static final String LEFT_ARM = "left_arm";

    private ChainmailChestplate() { }

    public static LayerDefinition createLayer() {
        var shape = ChainmailChestplateShape.get();
        var mesh = new MeshDefinition();
        ArmorPieces.define(mesh.getRoot(), BODY, shape.body(), false);
        ArmorPieces.define(mesh.getRoot(), RIGHT_ARM, shape.rightArm(), false);
        ArmorPieces.define(mesh.getRoot(), LEFT_ARM, shape.rightArm().mirrored(), true);
        return LayerDefinition.create(mesh, ChainmailChestplateShape.TEXTURE_WIDTH, shape.textureHeight());
    }
}
