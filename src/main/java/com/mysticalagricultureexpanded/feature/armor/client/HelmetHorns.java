package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

/**
 * The Awakened Supremium helmet's horns as a model: {@link #HORNS}, holding {@link #RIGHT} and {@link #LEFT}, to be drawn
 * in the head's space (see {@link HelmetHornLayer}). Built from {@link HelmetHornShape}.
 */
public final class HelmetHorns {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MysticalAgricultureExpanded.resource("awakened_supremium_horns"), "main");
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/entity/awakened_supremium_horns.png");
    public static final String HORNS = "horns";
    public static final String RIGHT = "right_horns";
    public static final String LEFT = "left_horns";

    private HelmetHorns() { }

    public static LayerDefinition createLayer() {
        var shape = HelmetHornShape.get();
        var mesh = new MeshDefinition();
        var horns = mesh.getRoot().addOrReplaceChild(HORNS, CubeListBuilder.create(), PartPose.ZERO);
        ArmorPieces.define(horns, RIGHT, shape.right(), false);
        ArmorPieces.define(horns, LEFT, shape.right().mirrored(), true);
        return LayerDefinition.create(mesh, HelmetHornShape.TEXTURE_WIDTH, shape.textureHeight());
    }
}
