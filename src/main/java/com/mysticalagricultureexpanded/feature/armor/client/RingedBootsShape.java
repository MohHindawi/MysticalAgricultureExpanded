package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Box;
import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;

import java.util.List;

import static com.mysticalagricultureexpanded.feature.armor.client.LegLayers.INNER;
import static com.mysticalagricultureexpanded.feature.armor.client.LegLayers.layer;
import static com.mysticalagricultureexpanded.feature.armor.client.LegLayers.walls;

/**
 * The shape of the reshaped Awakened Supremium boots: built up from small parts, as the rest of the reshaped set is.
 * It replaces MA's boots boxes.
 * <p>
 * The right boot, in its leg's space (pixels, +y down, the face towards -z, its outside at -x; the leg spans x -2..2,
 * y 0..12, z -2..2 round its hip joint, the sole of the foot at y 12, and x 1.9 is the middle between the legs): walls
 * round the shin from under the leggings' knee ring, a flared cuff of two raised layers, two raised rings down the
 * shin like the horns', a fan with a boss over the outside of the ankle like the leggings' knee, a toe cap with a
 * rolled top edge and a ridge down the middle, a sole standing out round the foot and on under the toe, and a heel.
 * The walls stop at the middle, as the leggings' do, and a strip set back from them covers the leg's inside beyond.
 * The left boot is its mirror image.
 * <p>
 * The walls and the cuff hold the leggings' shin, its plate and hem (MA's leggings' or the reshaped ones'), and the
 * wearer's pants. No two faces are in one plane, with each other, the wearer, its pants, the rest of the reshaped set
 * or MA's leggings, so none flicker. Its boxes and their shades are as {@link ArmorPieces} describes.
 */
public final class RingedBootsShape implements ArmorPieces.Shape {
    public static final int TEXTURE_WIDTH = 128;
    /** The strip over the leg's inside beyond the middle: how far in, and its half-depth. */
    static final double INNER_STRIP = 2.6, INNER_STRIP_Z = 2.6;
    /** The walls: their outside, half-depth and corner cut, and the boot's top, under the leggings' knee ring (y 4.3..6). */
    static final double OUT = -2.95, RZ = 2.95, CUT = 0.3, TOP = 6.1;
    /** The sole's top and bottom: from inside the foot to below it. */
    static final double SOLE_TOP = 12.1, SOLE_BOTTOM = 12.7;
    /** Where the rings down the shin start, and how far apart they are. */
    private static final double RING_TOP = 8.0, RING_STEP = 1.6;

    private static final RingedBootsShape INSTANCE = new RingedBootsShape();

    private final Piece rightBoot;
    private final List<Box> boxes;
    private final int textureHeight;

    private RingedBootsShape() {
        var builder = new ArmorPieces.Builder(TEXTURE_WIDTH);
        this.rightBoot = boot(builder).frozen();
        this.boxes = builder.boxes();
        this.textureHeight = builder.textureHeight();
    }

    public static RingedBootsShape get() {
        return INSTANCE;
    }

    /** The right boot, in its leg's space. */
    public Piece rightBoot() {
        return this.rightBoot;
    }

    @Override
    public List<Box> boxes() {
        return this.boxes;
    }

    @Override
    public int textureWidth() {
        return TEXTURE_WIDTH;
    }

    @Override
    public int textureHeight() {
        return this.textureHeight;
    }

    private static Piece boot(ArmorPieces.Builder builder) {
        var boot = Piece.at(0, 0, 0, 0, 0, 0);
        // the walls, under the cuff, and the strip over the inside, down into the sole
        walls(builder, boot, TOP + 0.12, SOLE_TOP + 0.05, OUT, RZ, CUT, 4.0);
        builder.box(boot, INNER, TOP + 0.2, -INNER_STRIP_Z, INNER_STRIP, SOLE_BOTTOM - 0.2, INNER_STRIP_Z, 3.8);
        // the flared cuff: a wide rim over a narrower band
        layer(builder, boot, TOP, TOP + 0.55, OUT - 0.45, RZ + 0.45, 0.4, INNER - 0.06, 5.3);
        layer(builder, boot, TOP + 0.45, TOP + 1.2, OUT - 0.22, RZ + 0.22, 0.32, INNER - 0.14, 4.4);
        // raised rings down the shin, ending at different places towards the other leg
        for (int k = 0; k < 2; k++) {
            double y0 = RING_TOP + RING_STEP * k;
            layer(builder, boot, y0, y0 + 0.5, OUT - 0.17, RZ + 0.17, 0.3, INNER - 0.06 - 0.06 * k, 5.2);
        }
        // the fan over the outside of the ankle, with a boss
        builder.box(boot, OUT - 0.55, 9.0, -1.3, OUT - 0.1, 11.2, 1.3, 4.5);
        builder.box(boot, OUT - 0.75, 9.6, -0.65, OUT - 0.45, 10.6, 0.65, 5.7);
        toeCap(builder, boot);
        // the sole, standing out round the foot and on under the toe, and the heel
        layer(builder, boot, SOLE_TOP, SOLE_BOTTOM, OUT - 0.2, RZ + 0.2, 0.3, INNER, 2.6);
        builder.box(boot, -2.7, SOLE_TOP + 0.08, -RZ - 0.85, 1.7, SOLE_BOTTOM - 0.08, -RZ + 0.3, 2.6);
        builder.box(boot, -2.3, 11.1, RZ - 0.1, 1.2, SOLE_TOP + 0.04, RZ + 0.38, 3.4);
        return boot;
    }

    /** A cap standing out in front of the toe, down into the sole, with a rolled top edge and a ridge down the middle. */
    private static void toeCap(ArmorPieces.Builder builder, Piece boot) {
        builder.box(boot, -2.45, 10.8, -RZ - 0.55, 1.6, SOLE_TOP + 0.2, -RZ + 0.2, 4.4);
        builder.box(boot, -2.52, 10.7, -RZ - 0.68, 1.67, 11.05, -RZ + 0.05, 5.3);
        builder.box(boot, -0.6, 11.0, -RZ - 0.8, -0.2, SOLE_TOP + 0.3, -RZ - 0.4, 5.8);
    }
}
