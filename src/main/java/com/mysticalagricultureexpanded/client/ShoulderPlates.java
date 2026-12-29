package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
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
        add(mesh.getRoot(), RIGHT, shape.right(), false);
        add(mesh.getRoot(), LEFT, shape.right().mirrored(), true);
        return LayerDefinition.create(mesh, ShoulderPlateShape.TEXTURE_WIDTH, shape.textureHeight());
    }

    /** Adds a piece and its children as parts, its boxes as cubes; mirrored ones get mirrored texture, as vanilla's left arm. */
    private static void add(PartDefinition parent, String name, ShoulderPlateShape.Piece piece, boolean mirrored) {
        var cubes = CubeListBuilder.create().mirror(mirrored);
        for (var box : piece.boxes())
            cubes.texOffs(box.u(), box.v()).addBox((float) box.x0(), (float) box.y0(), (float) box.z0(),
                    (float) box.width(), (float) box.height(), (float) box.depth());
        var pose = PartPose.offsetAndRotation((float) piece.x(), (float) piece.y(), (float) piece.z(),
                (float) Math.toRadians(piece.xRot()), (float) Math.toRadians(piece.yRot()), (float) Math.toRadians(piece.zRot()));
        var part = parent.addOrReplaceChild(name, cubes, pose);
        for (int i = 0; i < piece.children().size(); i++)
            add(part, "piece" + i, piece.children().get(i), mirrored);
    }
}
