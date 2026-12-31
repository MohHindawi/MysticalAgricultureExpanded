package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Box;
import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * The shape of the reshaped Awakened Supremium helmet, in the head's model space: pixels, +y down, the face towards -z,
 * the wearer's right at -x. It replaces MA's helmet box (x -5..5, y -9..1, z -5..5), built up from small parts as the
 * horns are: walls round the head with their upright corners cut off, under a stepped top, with raised rings round them
 * at the brow, the middle and the top, a ridged crest from the brow over the top to the back, a nose guard, guards over
 * the cheeks and ears with rolled lower edges, and a neck guard of three bands, each flaring out from under the one
 * above. The face is left open between the cheek guards.
 * <p>
 * No two faces are in one plane, with each other, the head and hat layer, or the horns, so none flicker. Its boxes and
 * their shades are as {@link ArmorPieces} describes.
 */
public final class RingedHelmetShape implements ArmorPieces.Shape {
    public static final int TEXTURE_WIDTH = 128;
    /** The walls' half-width, the brow (the walls' bottom at the front), the walls' top, and how much of a layer's half-width is left at its cut corners. */
    static final double WALL = 5.2, BROW = -4.6, RIM = -8.6, CHAMFER = 0.9;
    /** The stepped top's layers, bottom first: {top, half-width, share of the half-width left at the corners}. */
    private static final double[][] TOP = { { -9.1, 4.7, 0.86 }, { -9.55, 4.1, 0.82 }, { -9.95, 3.1, 0.78 } };

    private static final RingedHelmetShape INSTANCE = new RingedHelmetShape();

    private final Piece helmet;
    private final List<Box> boxes;
    private final int textureHeight;

    private RingedHelmetShape() {
        var builder = new ArmorPieces.Builder(TEXTURE_WIDTH);
        var helmet = Piece.at(0, 0, 0, 0, 0, 0);
        ring(builder, helmet, RIM, BROW, WALL, 4.3);
        top(builder, helmet);
        // the rings: at the brow, its bottom below the walls'; round the middle; and at the top of the walls
        ring(builder, helmet, BROW - 0.7, BROW + 0.08, WALL + 0.25, 5.0);
        ring(builder, helmet, -7.15, -6.85, WALL + 0.15, 4.9);
        ring(builder, helmet, RIM - 0.15, RIM + 0.15, WALL + 0.12, 5.1);
        builder.strip(helmet, 0, 0.35, 0.35, 5.0, crest(-5.3), true);
        nose(builder, helmet);
        cheeks(builder, helmet);
        neck(builder, helmet);
        this.helmet = helmet.frozen();
        this.boxes = builder.boxes();
        this.textureHeight = builder.textureHeight();
    }

    public static RingedHelmetShape get() {
        return INSTANCE;
    }

    /** The helmet, in the head's space. */
    public Piece helmet() {
        return this.helmet;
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

    /** A square layer round the head of half-width r, its corners cut to {@link #CHAMFER} of it. */
    private static void ring(ArmorPieces.Builder builder, Piece helmet, double y0, double y1, double r, double shade) {
        layer(builder, helmet, y0, y1, r, CHAMFER, shade);
    }

    private static void layer(ArmorPieces.Builder builder, Piece helmet, double y0, double y1, double r, double left, double shade) {
        builder.layer(helmet, 0, y0, y1, r, r, r * (1 - left), shade);
    }

    /** The stepped top, each layer reaching a little down into the one below. */
    private static void top(ArmorPieces.Builder builder, Piece helmet) {
        double bottom = RIM;
        for (int i = 0; i < TOP.length; i++) {
            layer(builder, helmet, TOP[i][0], bottom + 0.05, TOP[i][1], TOP[i][2], 4.6 + 0.2 * i);
            bottom = TOP[i][0];
        }
    }

    /**
     * The crest's path down the middle, as {y, z} points: up the front from height {@code from} to the top of the walls,
     * over the stepped top's layers, and down the back to the same height.
     */
    private static List<double[]> crest(double from) {
        var front = new ArrayList<double[]>();
        front.add(new double[] { from, -WALL });
        front.add(new double[] { RIM, -WALL });
        for (var layer : TOP)
            front.add(new double[] { layer[0], -layer[1] });
        var path = new ArrayList<>(front);
        for (int i = front.size() - 1; i >= 0; i--)
            path.add(new double[] { front.get(i)[0], -front.get(i)[1] });
        return path;
    }

    /** The nose guard, from the brow down, with a bright ridge and a flared tip. */
    private static void nose(ArmorPieces.Builder builder, Piece helmet) {
        builder.box(helmet, -0.45, BROW, -WALL - 0.3, 0.45, -2.6, -WALL + 0.25, 4.6);
        builder.box(helmet, -0.15, BROW - 0.1, -WALL - 0.45, 0.15, -2.75, -WALL - 0.2, 5.8);
        builder.box(helmet, -0.3, -2.62, -WALL - 0.2, 0.3, -2.2, -WALL + 0.2, 4.4);
    }

    /** Guards over the cheeks and ears, the face left open, their lower edges rolled; and the back between them. */
    private static void cheeks(ArmorPieces.Builder builder, Piece helmet) {
        var cheek = Piece.at(0, 0, 0, 0, 0, 0);
        builder.box(cheek, -WALL, BROW - 0.05, -1.6, -WALL + 0.6, -2.4, WALL - 0.1, 4.1);
        builder.box(cheek, -WALL + 0.02, BROW - 0.05, -3.0, -WALL + 0.58, -3.5, -1.55, 4.1);
        builder.box(cheek, -WALL - 0.15, -2.7, -1.65, -WALL + 0.45, -2.35, WALL + 0.05, 5.1);
        builder.box(cheek, -WALL - 0.12, -3.75, -3.05, -WALL + 0.45, -3.45, -1.5, 5.1);
        ArmorPieces.Builder.both(helmet, cheek);
        builder.box(helmet, -WALL + 0.4, BROW - 0.05, WALL - 0.6, WALL - 0.4, -2.4, WALL, 4.1);
    }

    /** Three bands below the back, each flaring out from under the one above, with rolled lower edges. */
    private static void neck(ArmorPieces.Builder builder, Piece helmet) {
        for (int k = 0; k < 3; k++) {
            double y = -2.6 + k * 0.95, half = WALL - 0.1 + 0.12 * k;
            var band = Piece.at(0, y, WALL - 0.5 + 0.12 * k, 9 + 3 * k, 0, 0);
            builder.box(band, -half, 0, 0, half, 1.15, 0.5, 4.2 + 0.1 * k);
            builder.box(band, -half - 0.05, 0.85, -0.05, half + 0.05, 1.2, 0.7, 5.0);
            helmet.children().add(band);
        }
    }
}
