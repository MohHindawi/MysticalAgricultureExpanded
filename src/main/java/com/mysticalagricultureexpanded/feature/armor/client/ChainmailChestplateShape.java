package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Box;
import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The shape of the reshaped Awakened Supremium chestplate: a mail shirt over the torso and arms, built up from small
 * parts as the helmet and horns are. It replaces MA's chestplate boxes.
 * <p>
 * The body, in the body's model space (pixels, +y down, the face towards -z, the wearer's right at -x; the torso spans x
 * -4..4, y 0..12, z -2..2): dark walls with their upright corners cut off, from the collar to a hem below the waist,
 * under rows of mail, with a raised collar, a belt, a ringed hem and a ridged keel down the front and the back. The
 * right arm, in its arm's space (the arm spans x -3..1, y -2..10, z -2..2 round its shoulder joint, its outside at -x),
 * starting under the shoulder plates: walls under mail down to a raised ring at the elbow and on to a flared cuff with a
 * rolled edge. The left arm is its mirror image.
 * <p>
 * The mail is a box per row of links on each face of the walls, every other row standing a little further out, its
 * links shifted half a link; the links are painted on (see {@link #linkRows()}), at {@value #TEXELS_PER_PIXEL} texels
 * a pixel, so the gaps between them can be a quarter of a pixel. No two faces are in one plane, with each other, the
 * wearer, its jacket and sleeves, the helmet, the horns or the shoulder plates, so none flicker. Its boxes and their
 * shades are as {@link ArmorPieces} describes.
 */
public final class ChainmailChestplateShape implements ArmorPieces.Shape {
    public static final int TEXTURE_WIDTH = 128, TEXELS_PER_PIXEL = 4;
    /** The torso's walls: their half-widths, how much their corners are cut, their top, and the mail's hem. */
    static final double RX = 4.75, RZ = 2.75, CUT = 0.4, TOP = -0.2, HEM = 13.1;
    /** The arm's walls: their middle (x), half-width, corner cut, and their top under the shoulder plates and bottom at the wrist. */
    static final double ARM_X = -1, ARM_R = 2.6, ARM_CUT = 0.3, ARM_TOP = -2.5, ARM_BOTTOM = 10.4;
    /**
     * The corner cut of the rings standing 0.3 out of the walls, the collar's and the arm's: deeper than the walls', so the
     * rings' faces aren't in one plane with theirs, nor the collar's with the arm's walls beside it.
     */
    private static final double RING_CUT = 0.46, ARM_RING_CUT = 0.36;
    /** How far apart the mail's rows are, how tall each is, and how far the rows stand out, every other one further. */
    private static final double LINK_ROW = 0.75, LINK_HEIGHT = 0.6, LINK_PROUD = 0.2, LINK_PROUD_ODD = 0.27;
    /** How far short of the walls' cut corners the rows stop, so their ends aren't in one plane with the walls' faces. */
    private static final double ROW_SHORT = 0.04;
    /** The walls' shade, dark under the mail, so it shows between the rows. */
    private static final double WALL_SHADE = 2.4;

    private static final ChainmailChestplateShape INSTANCE = new ChainmailChestplateShape();

    private final Piece body;
    private final Piece rightArm;
    private final List<Box> boxes;
    private final Map<Box, Double> linkRows;
    private final int textureHeight;

    private ChainmailChestplateShape() {
        var builder = new ArmorPieces.Builder(TEXTURE_WIDTH);
        var links = new HashMap<Box, Double>();
        var body = Piece.at(0, 0, 0, 0, 0, 0);
        builder.layer(body, 0, TOP, HEM, RX, RZ, CUT, WALL_SHADE);
        // the collar and the belt, standing well out
        builder.layer(body, 0, TOP - 0.15, 0.5, RX + 0.25, RZ + 0.25, RING_CUT, 5.3);
        builder.layer(body, 0, 7.3, 8.1, RX + 0.3, RZ + 0.3, CUT, 5.4);
        // the mail, between the collar and the belt and below it to the ringed hem
        mail(builder, links, body, 0, 0.55, 7.3, RX, RZ, CUT);
        mail(builder, links, body, 0, 8.15, HEM, RX, RZ, CUT);
        builder.layer(body, 0, HEM - 0.05, HEM + 0.3, RX + 0.3, RZ + 0.3, CUT, 5.3);
        // the keel, up the front and down the back, so each side's segment faces out
        builder.strip(body, 0, 0.3, 0.4, 5.0, List.of(new double[] { 7.3, -RZ }, new double[] { 0.5, -RZ }), true);
        builder.strip(body, 0, 0.3, 0.4, 5.0, List.of(new double[] { 0.5, RZ }, new double[] { 7.3, RZ }), true);
        this.body = body.frozen();
        this.rightArm = arm(builder, links).frozen();
        this.boxes = builder.boxes();
        this.linkRows = Map.copyOf(links);
        this.textureHeight = builder.textureHeight();
    }

    public static ChainmailChestplateShape get() {
        return INSTANCE;
    }

    /** The body, in the body's space. */
    public Piece body() {
        return this.body;
    }

    /** The right arm, in its arm's space. */
    public Piece rightArm() {
        return this.rightArm;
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

    @Override
    public int texelsPerPixel() {
        return TEXELS_PER_PIXEL;
    }

    @Override
    public Map<Box, Double> linkRows() {
        return this.linkRows;
    }

    /** The right arm: walls under mail, a raised ring at the elbow, and a flared cuff with a rolled edge. */
    private static Piece arm(ArmorPieces.Builder builder, Map<Box, Double> links) {
        var arm = Piece.at(0, 0, 0, 0, 0, 0);
        builder.layer(arm, ARM_X, ARM_TOP, ARM_BOTTOM, ARM_R, ARM_R, ARM_CUT, WALL_SHADE);
        // starting part of a row off the torso's rows, where the arm overlaps it, so their faces aren't in one plane
        mail(builder, links, arm, ARM_X, ARM_TOP + 0.55, 5.0, ARM_R, ARM_R, ARM_CUT);
        mail(builder, links, arm, ARM_X, 5.85, 8.3, ARM_R, ARM_R, ARM_CUT);
        builder.layer(arm, ARM_X, 5.0, 5.8, ARM_R + 0.3, ARM_R + 0.3, ARM_RING_CUT, 5.4);
        // the cuff, none of its faces in one plane with the torso's front, back or mail rows, which the hand hangs by
        builder.layer(arm, ARM_X, 8.3, 9.6, ARM_R + 0.12, ARM_R + 0.12, ARM_CUT, 4.4);
        builder.layer(arm, ARM_X, 9.5, 10.6, ARM_R + 0.3, ARM_R + 0.3, ARM_RING_CUT, 4.7);
        builder.layer(arm, ARM_X, 10.3, 10.75, ARM_R + 0.5, ARM_R + 0.5, ARM_CUT, 5.5);
        return arm;
    }

    /**
     * Mail over the four flat faces of walls round x = cx, of half-widths rx and rz with their corners cut by
     * {@code cut}, from y0 down to y1: a box per row per face, every other row standing a little further out, its links
     * shifted half a link and a little brighter. Each row is recorded in {@code links} with its shift.
     */
    private static void mail(ArmorPieces.Builder builder, Map<Box, Double> links, Piece piece, double cx, double y0, double y1,
                             double rx, double rz, double cut) {
        double ax = rx - cut - ROW_SHORT, az = rz - cut - ROW_SHORT;
        int row = 0;
        for (double y = y0; y + LINK_HEIGHT <= y1 + 1e-6; y += LINK_ROW, row++) {
            boolean odd = row % 2 == 1;
            double proud = odd ? LINK_PROUD_ODD : LINK_PROUD, shade = odd ? 5.15 : 4.9, shift = odd ? 0.5 : 0;
            // the front and back, then the right side and left, each row sunk a little into the wall it's on
            links.put(builder.box(piece, cx - ax, y, -rz - proud, cx + ax, y + LINK_HEIGHT, -rz + 0.05, shade), shift);
            links.put(builder.box(piece, cx - rx - proud, y, -az, cx - rx + 0.05, y + LINK_HEIGHT, az, shade - 0.2), shift);
            links.put(builder.box(piece, cx - ax, y, rz - 0.05, cx + ax, y + LINK_HEIGHT, rz + proud, shade), shift);
            links.put(builder.box(piece, cx + rx - 0.05, y, -az, cx + rx + proud, y + LINK_HEIGHT, az, shade - 0.2), shift);
        }
    }
}
