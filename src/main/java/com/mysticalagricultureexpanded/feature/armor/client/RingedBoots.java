package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

/**
 * The reshaped Awakened Supremium boots as a model: {@link #RIGHT_BOOT} and {@link #LEFT_BOOT}, each to be drawn in its
 * leg's space (see {@link RingedBootsLayer}). Built from {@link RingedBootsShape}.
 */
public final class RingedBoots {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MysticalAgricultureExpanded.resource("awakened_supremium_boots"), "main");
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/entity/awakened_supremium_boots.png");
    public static final String RIGHT_BOOT = "right_boot";
    public static final String LEFT_BOOT = "left_boot";

    private RingedBoots() { }

    public static LayerDefinition createLayer() {
        var shape = RingedBootsShape.get();
        var mesh = new MeshDefinition();
        ArmorPieces.define(mesh.getRoot(), RIGHT_BOOT, shape.rightBoot(), false);
        ArmorPieces.define(mesh.getRoot(), LEFT_BOOT, shape.rightBoot().mirrored(), true);
        return LayerDefinition.create(mesh, RingedBootsShape.TEXTURE_WIDTH, shape.textureHeight());
    }
}
