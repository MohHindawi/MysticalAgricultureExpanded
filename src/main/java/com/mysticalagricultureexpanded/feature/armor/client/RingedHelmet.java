package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.resources.Identifier;

/**
 * The reshaped Awakened Supremium helmet as a model: {@link #HELMET}, to be drawn in the head's space (see
 * {@link RingedHelmetLayer}). Built from {@link RingedHelmetShape}.
 */
public final class RingedHelmet {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(MysticalAgricultureExpanded.resource("awakened_supremium_helmet"), "main");
    public static final Identifier TEXTURE = MysticalAgricultureExpanded.resource("textures/entity/awakened_supremium_helmet.png");
    public static final String HELMET = "helmet";

    private RingedHelmet() { }

    public static LayerDefinition createLayer() {
        var shape = RingedHelmetShape.get();
        var mesh = new MeshDefinition();
        ArmorPieces.define(mesh.getRoot(), HELMET, shape.helmet(), false);
        return LayerDefinition.create(mesh, RingedHelmetShape.TEXTURE_WIDTH, shape.textureHeight());
    }
}
