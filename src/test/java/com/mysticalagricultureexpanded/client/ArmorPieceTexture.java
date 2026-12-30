package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.testing.DocCanvas;
import net.minecraft.resources.Identifier;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
import java.util.TreeSet;

/**
 * Paints the textures of the pieces this mod adds to worn armor: each box's patch in shades of MA's own worn Awakened
 * Supremium armor, the box's {@link ArmorPieces.Box#shade() shade} with some noise and, on its sides, MA's scattered
 * bright flecks. The shipped textures are these paintings (see {@link ArmorPieceTextureTest}).
 */
enum ArmorPieceTexture {
    SHOULDER_PLATES(ShoulderPlateShape.get(), 61, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_shoulder_plates.png"),
    HORNS(HelmetHornShape.get(), 67, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_horns.png");

    /** MA's worn Awakened Supremium armor, whose colours the pieces use. */
    static final Identifier ARMOR = Identifier.parse("mysticalagriculture:entity/equipment/humanoid/awakened_supremium");
    private static final int SHADES = 7;
    private static final double NOISE = 1.1;
    private static final double FLECKS = 0.12;

    final ArmorPieces.Shape shape;
    private final long seed;
    /** Where the texture is shipped, under the resources. */
    final String shipped;

    ArmorPieceTexture(ArmorPieces.Shape shape, long seed, String shipped) {
        this.shape = shape;
        this.seed = seed;
        this.shipped = shipped;
    }

    BufferedImage paint() {
        var ramp = ramp(DocCanvas.texture(ARMOR));
        var image = new BufferedImage(this.shape.textureWidth(), this.shape.textureHeight(), BufferedImage.TYPE_INT_ARGB);
        var boxes = this.shape.boxes();
        for (int k = 0; k < boxes.size(); k++) {
            var box = boxes.get(k);
            var random = new Random(this.seed + k);
            for (int j = 0; j < box.textureHeight(); j++)
                for (int i = 0; i < box.textureWidth(); i++) {
                    double shade = box.shade() + (random.nextDouble() - 0.5) * NOISE;
                    // the top and bottom faces take the patch's first rows, the sides the rest
                    if (j + 0.5 >= box.depth() && random.nextDouble() < FLECKS)
                        shade += 1;
                    image.setRGB(box.u() + i, box.v() + j, 0xFF000000 | ramp[(int) Math.max(0, Math.min(SHADES - 1, Math.round(shade)))]);
                }
        }
        return image;
    }

    /** {@value #SHADES} colours of a texture, darkest first, spread evenly over its distinct opaque ones. */
    static int[] ramp(BufferedImage texture) {
        var colours = new TreeSet<Integer>();
        for (int y = 0; y < texture.getHeight(); y++)
            for (int x = 0; x < texture.getWidth(); x++)
                if (texture.getRGB(x, y) >>> 24 > 0)
                    colours.add(texture.getRGB(x, y) & 0xFFFFFF);
        var sorted = new ArrayList<>(colours);
        sorted.sort(Comparator.comparingDouble(c -> 0.299 * (c >> 16 & 255) + 0.587 * (c >> 8 & 255) + 0.114 * (c & 255)));
        var ramp = new int[SHADES];
        for (int i = 0; i < SHADES; i++)
            ramp[i] = sorted.get(Math.min(sorted.size() - 1, i * sorted.size() / SHADES));
        return ramp;
    }
}
