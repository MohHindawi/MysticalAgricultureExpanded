package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.client.ArmorPieces.Box;
import com.mysticalagricultureexpanded.client.ArmorPieces.Piece;

import java.util.List;

/**
 * The shape of the reshaped Awakened Supremium leggings: plate over the legs, built up from small parts as the helmet
 * and chestplate are. It replaces MA's leggings boxes.
 * <p>
 * The right leg, in its leg's space (pixels, +y down, the face towards -z, its outside at -x; the leg spans x -2..2,
 * y 0..12, z -2..2 round its hip joint, and x 1.9 is the middle between the legs): a narrower top up into the hips,
 * walls over the thigh under three lames, each tucked under the one above with a rolled lower edge, a raised ring at
 * the knee with a ridged plate over its front and a fan over its outside, and narrower walls over the shin, inside MA's
 * boots, with a ridged plate down its front and a hem. Each leg's walls stop at the middle, so the legs' fronts and
 * backs meet edge to edge; a strip set back from them covers the leg's inside beyond. The left leg is its mirror image.
 * <p>
 * The waist, in the body's space (the torso spans x -4..4, y 0..12, z -2..2): walls round the hips, a belt and its
 * buckle, inside MA's and the game's chestplates. It's drawn only when the reshaped chestplate isn't, as that one's hem
 * covers it (see {@link PlatedLeggingsLayer}).
 * <p>
 * No two faces are in one plane, with each other, the wearer, its pants and jacket, the rest of the reshaped set, or
 * MA's boots, so none flicker. Its boxes and their shades are as {@link ArmorPieces} describes.
 */
public final class PlatedLeggingsShape implements ArmorPieces.Shape {
    public static final int TEXTURE_WIDTH = 128;
    /** Where each leg's walls stop towards the other leg, and the strip over its inside beyond: how far in, and its half-depth. */
    static final double INNER = 1.9, INNER_STRIP = 2.45, INNER_STRIP_Z = 2.4;
    /** The thigh's walls: their outside, half-depth, corner cut, top (under the chestplate's hem) and bottom (in the knee ring). */
    static final double OUT = -2.65, RZ = 2.6, CUT = 0.3, TOP = 1.2, THIGH_BOTTOM = 5.9;
    /** The shin's walls, inside MA's boots (x and z ±2.9 from leg y 6): their outside, half-depth, corner cut, top and bottom. */
    static final double SHIN_OUT = -2.5, SHIN_RZ = 2.5, SHIN_CUT = 0.2, SHIN_TOP = 5.6, BOTTOM = 10.25;
    /** The knee ring's top and bottom. */
    private static final double KNEE_TOP = 4.3, KNEE_BOTTOM = 6.0;
    /**
     * Where each lame, and its rolled edge, stops towards the other leg: no two that overlap at one place, so their ends
     * aren't in one plane.
     */
    private static final double[] LAME_ENDS = { 1.84, 1.58, 1.45 }, EDGE_ENDS = { 1.71, 1.71, 1.66 };
    /** How far a layer's second box is inset top and bottom, and how much shorter its first is towards the other leg. */
    private static final double INSET = 0.06, END_SHORT = 0.08;

    private static final PlatedLeggingsShape INSTANCE = new PlatedLeggingsShape();

    private final Piece waist;
    private final Piece rightLeg;
    private final List<Box> boxes;
    private final int textureHeight;

    private PlatedLeggingsShape() {
        var builder = new ArmorPieces.Builder(TEXTURE_WIDTH);
        this.waist = waist(builder).frozen();
        this.rightLeg = leg(builder).frozen();
        this.boxes = builder.boxes();
        this.textureHeight = builder.textureHeight();
    }

    public static PlatedLeggingsShape get() {
        return INSTANCE;
    }

    /** The waist, in the body's space. */
    public Piece waist() {
        return this.waist;
    }

    /** The right leg, in its leg's space. */
    public Piece rightLeg() {
        return this.rightLeg;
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

    /** Walls round the hips, and a belt standing out of them with a buckle at the front. */
    private static Piece waist(ArmorPieces.Builder builder) {
        var waist = Piece.at(0, 0, 0, 0, 0, 0);
        builder.layer(waist, 0, 9.8, 12.6, 4.62, 2.68, 0.3, 4.0);
        builder.layer(waist, 0, 10.3, 11.2, 4.85, 2.84, 0.4, 5.3);
        builder.box(waist, -0.7, 10.1, -2.92, 0.7, 11.4, -2.6, 5.8);
        return waist;
    }

    private static Piece leg(ArmorPieces.Builder builder) {
        var leg = Piece.at(0, 0, 0, 0, 0, 0);
        // the thigh: a narrower top up into the hips, then walls from under the chestplate's hem into the knee ring
        builder.box(leg, -2.35, 0, -2.55, INNER, TOP + 0.05, 2.55, 3.4);
        walls(builder, leg, TOP, THIGH_BOTTOM, OUT, RZ, CUT, 4.0);
        walls(builder, leg, SHIN_TOP, BOTTOM, SHIN_OUT, SHIN_RZ, SHIN_CUT, 3.9);
        builder.box(leg, INNER, 0, -INNER_STRIP_Z, INNER_STRIP, BOTTOM - 0.1, INNER_STRIP_Z, 3.8);
        // lames round the thigh, each tucked under the one above and standing out less, with a rolled lower edge
        for (int k = 0; k < LAME_ENDS.length; k++) {
            double y0 = 1.45 + 0.98 * k, y1 = y0 + 1.15, proud = 0.24 - 0.05 * k;
            layer(builder, leg, y0, y1, OUT - proud, RZ + proud, CUT, LAME_ENDS[k], 4.2 + 0.1 * k);
            layer(builder, leg, y1 - 0.3, y1 + 0.05, OUT - proud - 0.13, RZ + proud + 0.13, proud + 0.06, EDGE_ENDS[k], 5.2);
        }
        knee(builder, leg);
        // a plate down the front of the shin, with a ridge, and the hem, inside the boots
        builder.box(leg, -1.85, 6.2, -SHIN_RZ - 0.26, 1.05, 9.55, -SHIN_RZ + 0.1, 4.6);
        builder.box(leg, -0.6, 6.3, -SHIN_RZ - 0.34, -0.2, 9.45, -SHIN_RZ - 0.1, 5.8);
        layer(builder, leg, BOTTOM - 0.55, BOTTOM, SHIN_OUT - 0.15, SHIN_RZ + 0.15, SHIN_CUT, INNER - 0.06, 5.2);
        return leg;
    }

    /** The knee: a raised ring, a plate over its front with a ridge, and a fan over its outside. */
    private static void knee(ArmorPieces.Builder builder, Piece leg) {
        layer(builder, leg, KNEE_TOP, KNEE_BOTTOM, OUT - 0.4, RZ + 0.4, 0.28, INNER - 0.06, 5.0);
        builder.box(leg, -1.9, 3.6, -RZ - 0.7, 1.1, 5.8, -RZ - 0.1, 4.6);
        builder.box(leg, -0.6, 3.8, -RZ - 0.9, -0.2, 5.6, -RZ - 0.6, 5.8);
        builder.box(leg, OUT - 0.7, 4.0, -1.3, OUT - 0.3, 5.6, 1.3, 4.5);
        builder.box(leg, OUT - 0.9, 4.5, -0.7, OUT - 0.6, 5.1, 0.7, 5.7);
    }

    /**
     * Walls round the leg from y0 to y1, as {@link ArmorPieces.Builder#layer} but open towards the other leg: their
     * outside at {@code out} with its corners cut by {@code cut}, half-depth rz, reaching in to the middle.
     */
    private static void walls(ArmorPieces.Builder builder, Piece leg, double y0, double y1, double out, double rz, double cut, double shade) {
        builder.box(leg, out, y0, -rz + cut, INNER, y1, rz - cut, shade);
        builder.box(leg, out + cut, y0 + INSET, -rz, INNER, y1 - INSET, rz, shade - 0.15);
    }

    /**
     * A raised layer round the leg, as {@link #walls} but stopping short of the middle at {@code end}, its first box a
     * little shorter, so the two boxes' ends aren't in one plane.
     */
    private static void layer(ArmorPieces.Builder builder, Piece leg, double y0, double y1, double out, double rz, double cut, double end, double shade) {
        builder.box(leg, out, y0, -rz + cut, end - END_SHORT, y1, rz - cut, shade);
        builder.box(leg, out + cut, y0 + INSET, -rz, end, y1 - INSET, rz, shade - 0.15);
    }
}
