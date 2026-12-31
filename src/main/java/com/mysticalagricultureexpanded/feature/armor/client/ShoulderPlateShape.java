package com.mysticalagricultureexpanded.feature.armor.client;

import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Box;
import com.mysticalagricultureexpanded.feature.armor.client.ArmorPieces.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * The shape of the Awakened Supremium chestplate's shoulder plates, in the right arm's model space: pixels, +y down,
 * -x away from the body, the origin on the shoulder joint. The armored arm spans x -4..2, y -3..11, z -3..3 there. The
 * left plate is the mirror image.
 * <p>
 * Seen from the front it's a profile of strips: two plates climbing from the neck to a rolled ridge, a plate down the
 * outside of the arm ending in a rolled flare, then two lames, each tucked under the one above. Seen from below, the
 * cap is closed at the front and back by side plates, and each lame is carried round the arm's front and back as a band
 * with a rolled lower edge, so the plates ring the arm instead of hanging off it. Its boxes and their shades are as
 * {@link ArmorPieces} describes.
 */
public final class ShoulderPlateShape implements ArmorPieces.Shape {
    public static final int TEXTURE_WIDTH = 64;

    /** A strip of the profile, running front to back. */
    private record Strip(double bend, double back, double width, double half, double thick, double lipLength, double lipAngle, double shade,
                         boolean rolled) { }

    /**
     * From the neck out: the plate to the ridge, the ridge (rolled along its top), the plate down the outside of the arm,
     * its flare (rolled), then two lames, each with a rolled flare. {@code bend} turns a strip from the one before (degrees
     * about z), {@code back} starts it that far back under the one before, {@code half} is its half depth front to back,
     * and a lip raises its front and back edges. Each flare is a little deeper or shallower than its strip, so their
     * front and back faces aren't in one plane where the bend overlaps them.
     */
    private static final Strip[] PROFILE = {
            new Strip(8, 0, 2.8, 3.5, 1.0, 1.4, 22, 4.5, false),
            new Strip(38, 0, 2.2, 3.5, 1.0, 1.4, 32, 4.6, true),
            new Strip(-134, 0, 2.0, 3.5, 1.0, 0, 0, 4.2, false),
            new Strip(6, 0, 0.6, 3.525, 1.0, 0, 0, 4.5, true),
            new Strip(-7, 0.6, 2.0, 3.55, 0.8, 0, 0, 4.0, false),
            new Strip(8, 0, 0.6, 3.575, 0.8, 0, 0, 4.4, true),
            new Strip(-8, 0.6, 2.0, 3.6, 0.8, 0, 0, 3.75, false),
            new Strip(8, 0, 0.6, 3.575, 0.8, 0, 0, 4.15, true)};
    private static final double START_X = -0.4, START_Y = -3.7, START_TILT = 8;
    private static final double LIP_SHADE = 4.9, ROLL_SHADE = 5.7, SIDE_SHADE = 4.3;
    /**
     * The side plates sit just outside the armored arm's front and back faces, z = ±3, their outsides just inside the
     * plates' ends, z = ±3.5, so no two faces lie in one plane: the game can't tell which of those is in front, and they
     * flicker.
     */
    private static final double SIDE_IN = 3.0, SIDE_OUT = 3.42;
    /** How far the rolled edges of the profile reach past their strips' ends, and the fillers stop short of them. */
    private static final double ROLL_OVER = 0.08, FILLER_SHORT = 0.04;
    /**
     * The rolled edges along the side plates: their height, how far they stand out from the plate, how far in from its
     * inside they start, and how far past its inner end and bottom they reach, so they share no face with it.
     */
    private static final double EDGE = 0.5, PROUD = 0.3, EDGE_IN = 0.05, EDGE_OVER = 0.05;
    /** The outside face of the armored arm. */
    private static final double ARM_OUTSIDE = -4;
    /** The side plates are built of boxes this wide (or tall), stepped to follow the profile. */
    private static final double STEP = 0.5;

    private static final ShoulderPlateShape INSTANCE = new ShoulderPlateShape();

    private final Piece right;
    private final List<Box> boxes;
    private final int textureHeight;

    private ShoulderPlateShape() {
        var builder = new ArmorPieces.Packer(TEXTURE_WIDTH);
        var frames = new ArrayList<double[]>();
        var profile = profile(builder, frames);
        var sides = sides(builder, frames);
        this.right = new Piece(0, 0, 0, 0, 0, 0, List.of(), List.of(profile, sides)).frozen();
        this.boxes = builder.boxes();
        this.textureHeight = builder.textureHeight();
    }

    public static ShoulderPlateShape get() {
        return INSTANCE;
    }

    /** The right shoulder's plate. */
    public Piece right() {
        return this.right;
    }

    /** Every box, in the order they were made (and packed into the texture). */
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

    // --- the profile ---------------------------------------------------------------------------------------------------

    /** The strips, each a child of the last; records each strip's frame (its space in the arm's) in {@code frames}. */
    private static Piece profile(ArmorPieces.Packer builder, List<double[]> frames) {
        var root = piece(START_X, START_Y, 0, 0, 0, START_TILT);
        var at = root;
        double[] frame = Frames.move(Frames.IDENTITY, START_X, START_Y, 0, 0, 0, START_TILT);
        for (int i = 0; i < PROFILE.length; i++) {
            var strip = PROFILE[i];
            var here = root;
            if (i > 0) {
                double along = -PROFILE[i - 1].width() + strip.back();
                here = piece(along, 0, 0, 0, 0, strip.bend());
                at.children().add(here);
                frame = Frames.move(frame, along, 0, 0, 0, 0, strip.bend());
            }
            frames.add(frame);
            double t = strip.thick() / 2;
            here.boxes().add(builder.box(-strip.width(), -t, -strip.half(), 0, t, strip.half(), strip.shade()));
            if (i > 0 && strip.back() == 0) {
                // fills the wedge a bend opens on its outer side: a block on the joint, square to the bisector
                var before = PROFILE[i - 1];
                double tf = Math.min(t, before.thick() / 2), hf = Math.min(strip.half(), before.half()) - FILLER_SHORT;
                var filler = piece(0, 0, 0, 0, 0, -strip.bend() / 2);
                filler.boxes().add(builder.box(-tf, -tf, -hf, tf, tf, hf, (strip.shade() + before.shade()) / 2));
                here.children().add(filler);
            }
            if (strip.rolled())
                here.boxes().add(builder.box(-strip.width() - 0.4, -t - 0.35, -strip.half() - ROLL_OVER, -strip.width() + 0.4, t + 0.05,
                        strip.half() + ROLL_OVER, ROLL_SHADE));
            if (strip.lipLength() > 0)
                for (int side = -1; side <= 1; side += 2) {
                    // one lip per strip and side, overlapping the next strip's lip a little so the joint closes
                    var lip = piece(0, 0, side * strip.half(), -side * strip.lipAngle(), 0, 0);
                    double l = strip.lipLength();
                    lip.boxes().add(side < 0 ? builder.box(-strip.width() - 0.15, -t, -l, 0.15, t, t, LIP_SHADE)
                            : builder.box(-strip.width() - 0.15, -t, -t, 0.15, t, l, LIP_SHADE));
                    here.children().add(lip);
                }
            at = here;
        }
        return root;
    }

    // --- the side plates and bands -------------------------------------------------------------------------------------

    /**
     * The cap closed at the front and back down to its flare, and each lame carried round the arm's front and back as a
     * band from the lame in to the plate's inner end, each with a rolled edge along its bottom meeting the lame's.
     */
    private static Piece sides(ArmorPieces.Packer builder, List<double[]> frames) {
        var sides = piece(0, 0, 0, 0, 0, 0);
        var top = centreLine(frames, 0, 2);
        var drop = centreLine(frames, 2, 4);
        double x0 = frames.get(0)[3];
        double capBottom = end(frames, 3)[1];
        // the cap's side plate: columns from the neck out to the arm's side, under the top plates
        for (double x = x0; x > ARM_OUTSIDE + 1e-6; x -= STEP) {
            double xa = Math.max(x - STEP, ARM_OUTSIDE);
            side(sides, builder, xa, lowestY(top, (x + xa) / 2), x, capBottom, SIDE_SHADE, 0, 0);
        }
        // and rows beside the arm, out to the plate going down it
        for (double y = lowestY(top, ARM_OUTSIDE) - 0.3; y < capBottom - 1e-6; y += STEP) {
            double yb = Math.min(y + STEP, capBottom), inside = innerX(drop, (y + yb) / 2);
            if (inside > -100)
                side(sides, builder, inside, y, ARM_OUTSIDE, yb, SIDE_SHADE, 0, 0);
        }
        edge(sides, builder, x0, end(frames, 3)[0], capBottom);
        // the lames, strips 4-5 and 6-7, each a band from its strip in to the plate's inner end, below the one above
        double above = capBottom;
        for (int lame = 0; lame < 2; lame++) {
            int first = 4 + 2 * lame;
            var line = centreLine(frames, first, first + 2);
            double bottom = end(frames, first + 1)[1], shade = PROFILE[first].shade();
            for (double y = above; y < bottom - 1e-6; y += STEP) {
                double yb = Math.min(y + STEP, bottom), inside = innerX(line, (y + yb) / 2);
                if (inside > -100)
                    side(sides, builder, inside, y, x0, yb, shade, 0, 0);
            }
            edge(sides, builder, x0, end(frames, first + 1)[0], bottom);
            above = bottom;
        }
        return sides;
    }

    /** A rolled edge along a side plate's bottom, from its inner end x0 out to {@code out}. */
    private static void edge(Piece sides, ArmorPieces.Packer builder, double x0, double out, double bottom) {
        side(sides, builder, x0 + EDGE_OVER, bottom - EDGE, out, bottom + EDGE_OVER, ROLL_SHADE, EDGE_IN, PROUD);
    }

    /** A plate on both the front and the back, its inside {@code in} out from the side plates', standing {@code proud} out beyond them. */
    private static void side(Piece sides, ArmorPieces.Packer builder, double xa, double ya, double xb, double yb, double shade, double in,
                             double proud) {
        for (int side = -1; side <= 1; side += 2) {
            double z0 = side < 0 ? -SIDE_OUT - proud : SIDE_IN + in, z1 = side < 0 ? -SIDE_IN - in : SIDE_OUT + proud;
            sides.boxes().add(builder.box(Math.min(xa, xb), Math.min(ya, yb), z0, Math.max(xa, xb), Math.max(ya, yb), z1, shade));
        }
    }

    /** Points along the middle of strips {@code from} to {@code to} (exclusive), in the arm's space (x, y). */
    private static List<double[]> centreLine(List<double[]> frames, int from, int to) {
        var points = new ArrayList<double[]>();
        for (int i = from; i < to; i++)
            for (int a = 0; a <= 400; a++) {
                double[] p = Frames.point(frames.get(i), -PROFILE[i].width() * a / 400, 0, 0);
                points.add(new double[] { p[0], p[1] });
            }
        return points;
    }

    /** The outer end of strip {@code i}'s middle, in the arm's space. */
    private static double[] end(List<double[]> frames, int i) {
        return Frames.point(frames.get(i), -PROFILE[i].width(), 0, 0);
    }

    /** The lowest (largest y) point near x. */
    private static double lowestY(List<double[]> points, double x) {
        double best = -1e9;
        for (var p : points)
            if (Math.abs(p[0] - x) < 0.03)
                best = Math.max(best, p[1]);
        return best;
    }

    /** The innermost (largest x) point near y, or below -100 for none. */
    private static double innerX(List<double[]> points, double y) {
        double best = -1e9;
        for (var p : points)
            if (Math.abs(p[1] - y) < 0.03)
                best = Math.max(best, p[0]);
        return best;
    }

    private static Piece piece(double x, double y, double z, double xRot, double yRot, double zRot) {
        return Piece.at(x, y, z, xRot, yRot, zRot);
    }

    // --- helpers -------------------------------------------------------------------------------------------------------

    /** Row-major 3×4 affine matrices, for finding where the strips end up while building the side plates. */
    private static final class Frames {
        static final double[] IDENTITY = { 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0 };

        /** {@code parent}, then moved by (x, y, z) and turned (degrees) about z, y and x, as a part is. */
        static double[] move(double[] parent, double x, double y, double z, double xRot, double yRot, double zRot) {
            double[] m = multiply(parent, new double[] { 1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z });
            m = multiply(m, rotation(2, zRot));
            m = multiply(m, rotation(1, yRot));
            return multiply(m, rotation(0, xRot));
        }

        static double[] point(double[] m, double x, double y, double z) {
            return new double[] { m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11] };
        }

        private static double[] multiply(double[] a, double[] b) {
            double[] r = new double[12];
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++)
                    r[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j];
                r[i * 4 + 3] = a[i * 4] * b[3] + a[i * 4 + 1] * b[7] + a[i * 4 + 2] * b[11] + a[i * 4 + 3];
            }
            return r;
        }

        private static double[] rotation(int axis, double degrees) {
            double c = Math.cos(Math.toRadians(degrees)), s = Math.sin(Math.toRadians(degrees));
            return switch (axis) {
                case 0 -> new double[] { 1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0 };
                case 1 -> new double[] { c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0 };
                default -> new double[] { c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0 };
            };
        }
    }
}
