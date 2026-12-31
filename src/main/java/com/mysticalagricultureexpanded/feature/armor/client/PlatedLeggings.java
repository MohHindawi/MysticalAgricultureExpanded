package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

/**
 * The reshaped Awakened Supremium leggings as a model: {@link #WAIST}, to be drawn in the body's space, and
 * {@link #RIGHT_LEG} and {@link #LEFT_LEG}, each in its leg's (see {@link PlatedLeggingsLayer}). Built from
 * {@link PlatedLeggingsShape}.
 */
public final class PlatedLeggings {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MysticalAgricultureExpanded.resource("awakened_supremium_leggings"), "main");
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/entity/awakened_supremium_leggings.png");
    public static final String WAIST = "waist";
    public static final String RIGHT_LEG = "right_leg";
    public static final String LEFT_LEG = "left_leg";

    private PlatedLeggings() { }

    public static LayerDefinition createLayer() {
        var shape = PlatedLeggingsShape.get();
        var mesh = new MeshDefinition();
        ArmorPieces.define(mesh.getRoot(), WAIST, shape.waist(), false);
        ArmorPieces.define(mesh.getRoot(), RIGHT_LEG, shape.rightLeg(), false);
        ArmorPieces.define(mesh.getRoot(), LEFT_LEG, shape.rightLeg().mirrored(), true);
        return LayerDefinition.create(mesh, PlatedLeggingsShape.TEXTURE_WIDTH, shape.textureHeight());
    }
}
