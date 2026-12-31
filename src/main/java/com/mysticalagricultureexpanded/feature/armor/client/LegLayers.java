package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;

/**
 * Walls and raised layers round a leg, in its leg's space (pixels, +y down, the face towards -z, its outside at -x),
 * open towards the other leg, as the reshaped leggings and boots are built. Each has its outer corners cut: a box with
 * its front and back corners cut away, and a second, set in at the top and bottom, filling them in front and behind.
 */
final class LegLayers {
    /** The middle between the legs, in a leg's space: where walls stop towards the other leg. */
    static final double INNER = 1.9;
    /** How far a layer's second box is inset top and bottom, and how much shorter its first is towards the other leg. */
    static final double INSET = 0.06, END_SHORT = 0.08;

    private LegLayers() { }

    /**
     * Walls round the leg from y0 to y1: their outside at {@code out} with its corners cut by {@code cut}, half-depth
     * rz, reaching in to the middle, so a leg's walls meet the other's edge to edge.
     */
    static void walls(ArmorPieces.Builder builder, Piece leg, double y0, double y1, double out, double rz, double cut, double shade) {
        builder.box(leg, out, y0, -rz + cut, INNER, y1, rz - cut, shade);
        builder.box(leg, out + cut, y0 + INSET, -rz, INNER, y1 - INSET, rz, shade - 0.15);
    }

    /**
     * A raised layer round the leg, as {@link #walls} but stopping short of the middle at {@code end}, its first box a
     * little shorter, so the two boxes' ends aren't in one plane.
     */
    static void layer(ArmorPieces.Builder builder, Piece leg, double y0, double y1, double out, double rz, double cut, double end, double shade) {
        builder.box(leg, out, y0, -rz + cut, end - END_SHORT, y1, rz - cut, shade);
        builder.box(leg, out + cut, y0 + INSET, -rz, end, y1 - INSET, rz, shade - 0.15);
    }
}
