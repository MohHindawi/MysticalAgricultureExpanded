package com.mysticalagricultureexpanded.feature.armor.client;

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
    HORNS(HelmetHornShape.get(), 67, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_horns.png"),
    HELMET(RingedHelmetShape.get(), 71, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_helmet.png"),
    CHESTPLATE(ChainmailChestplateShape.get(), 73, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_chestplate.png"),
    LEGGINGS(PlatedLeggingsShape.get(), 79, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_leggings.png"),
    BOOTS(RingedBootsShape.get(), 83, "assets/mysticalagricultureexpanded/textures/entity/awakened_supremium_boots.png");

    /** MA's worn Awakened Supremium armor, whose colours the pieces use. */
    static final Identifier ARMOR = Identifier.parse("mysticalagriculture:entity/equipment/humanoid/awakened_supremium");
    /** MA's Awakened Supremium leggings texture. */
    static final Identifier LEGGINGS_ARMOR = Identifier.parse("mysticalagriculture:entity/equipment/humanoid_leggings/awakened_supremium");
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
        int scale = this.shape.texelsPerPixel();
        var image = new BufferedImage(this.shape.textureWidth() * scale, this.shape.textureHeight() * scale, BufferedImage.TYPE_INT_ARGB);
        var boxes = this.shape.boxes();
        for (int k = 0; k < boxes.size(); k++) {
            var box = boxes.get(k);
            var random = new Random(this.seed + k);
            Double shift = this.shape.linkRows().get(box);
            for (int j = 0; j < box.textureHeight(); j++)
                for (int i = 0; i < box.textureWidth(); i++) {
                    double shade = box.shade() + (random.nextDouble() - 0.5) * NOISE;
                    // the top and bottom faces take the patch's first rows, the sides the rest
                    if (j + 0.5 >= box.depth() && random.nextDouble() < FLECKS)
                        shade += 1;
                    for (int tj = 0; tj < scale; tj++)
                        for (int ti = 0; ti < scale; ti++) {
                            int x = i * scale + ti, y = j * scale + tj;
                            double texel = shift == null ? shade : link(box, k, x, shift, scale);
                            image.setRGB(box.u() * scale + x, box.v() * scale + y, 0xFF000000 | ramp[(int) Math.max(0, Math.min(SHADES - 1, Math.round(texel)))]);
                        }
                }
        }
        return image;
    }

    /**
     * The shade at texel x along a mail row's patch: each link, a pixel long, in its own shade with noise and now and
     * then a fleck, and its last texel the darkest, the gap before the next. The row's links are shifted {@code shift}
     * links along.
     */
    private double link(ArmorPieces.Box box, int k, int x, double shift, int scale) {
        int along = x + (int) Math.round(shift * scale), link = along / scale;
        if (along % scale == scale - 1)
            return 0;
        var each = new Random(this.seed * 7919 + k * 104729L + link);
        return box.shade() + (each.nextDouble() - 0.5) * NOISE + (each.nextDouble() < FLECKS ? 1 : 0);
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
