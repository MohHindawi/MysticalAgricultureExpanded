package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

/**
 * The Awakened Supremium chestplate's shoulder plates as a model: {@link #RIGHT} and {@link #LEFT}, each to be drawn in
 * its arm's space (see {@link ShoulderPlateLayer}). Built from {@link ShoulderPlateShape}.
 */
public final class ShoulderPlates {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MysticalAgricultureExpanded.resource("awakened_supremium_shoulder_plates"), "main");
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/entity/awakened_supremium_shoulder_plates.png");
    public static final String RIGHT = "right_shoulder_plate";
    public static final String LEFT = "left_shoulder_plate";

    private ShoulderPlates() { }

    public static LayerDefinition createLayer() {
        var shape = ShoulderPlateShape.get();
        var mesh = new MeshDefinition();
        ArmorPieces.define(mesh.getRoot(), RIGHT, shape.right(), false);
        ArmorPieces.define(mesh.getRoot(), LEFT, shape.right().mirrored(), true);
        return LayerDefinition.create(mesh, ShoulderPlateShape.TEXTURE_WIDTH, shape.textureHeight());
    }
}
