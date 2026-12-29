package com.mysticalagricultureexpanded.client;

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
 * with a rolled lower edge, so the plates ring the arm instead of hanging off it.
 * <p>
 * Each box gets a patch of the texture to itself, {@link Box#textureWidth()} by {@link Box#textureHeight()}, packed in
 * rows in the order the boxes are made. Its {@link Box#shade()} is where it sits on the chestplate's colour ramp, darkest
 * 0 to brightest 6, which the texture is painted from.
 */
public final class ShoulderPlateShape {
    public static final int TEXTURE_WIDTH = 64;

    /** A strip of the profile, running front to back. */
    private record Strip(double bend, double back, double width, double half, double thick, double lipLength, double lipAngle, double shade,
                         boolean rolled) { }

    /**
     * From the neck out: the plate to the ridge, the ridge (rolled along its top), the plate down the outside of the arm,
     * its flare (rolled), then two lames, each with a rolled flare. {@code bend} turns a strip from the one before (degrees
     * about z), {@code back} starts it that far back under the one before, {@code half} is its half depth front to back,
     * and a lip raises its front and back edges.
     */
    private static final Strip[] PROFILE = {
            new Strip(8, 0, 2.8, 3.5, 1.0, 1.4, 22, 4.5, false),
            new Strip(38, 0, 2.2, 3.5, 1.0, 1.4, 32, 4.6, true),
            new Strip(-134, 0, 2.0, 3.5, 1.0, 0, 0, 4.2, false),
            new Strip(6, 0, 0.6, 3.5, 1.0, 0, 0, 4.5, true),
            new Strip(-7, 0.6, 2.0, 3.55, 0.8, 0, 0, 4.0, false),
            new Strip(8, 0, 0.6, 3.55, 0.8, 0, 0, 4.4, true),
            new Strip(-8, 0.6, 2.0, 3.6, 0.8, 0, 0, 3.75, false),
            new Strip(8, 0, 0.6, 3.6, 0.8, 0, 0, 4.15, true)};
    private static final double START_X = -0.4, START_Y = -3.7, START_TILT = 8;
    private static final double LIP_SHADE = 4.9, ROLL_SHADE = 5.7, SIDE_SHADE = 4.3;
    /** The side plates sit just outside the armored arm's front and back faces, z = ±3. */
    private static final double SIDE_IN = 3.0, SIDE_OUT = 3.5;
    /** The rolled edges along the side plates: their height, and how far they stand out from the plate. */
    private static final double EDGE = 0.5, PROUD = 0.2;
    /** The outside face of the armored arm. */
    private static final double ARM_OUTSIDE = -4;
    /** The side plates are built of boxes this wide (or tall), stepped to follow the profile. */
    private static final double STEP = 0.5;

    /** A box, from (x0, y0, z0) to (x1, y1, z1), its texture patch at (u, v). */
    public record Box(double x0, double y0, double z0, double x1, double y1, double z1, double shade, int u, int v) {
        public double width() { return this.x1 - this.x0; }

        public double height() { return this.y1 - this.y0; }

        public double depth() { return this.z1 - this.z0; }

        /** Texture pixels across its faces take, laid out as the game lays out a box: 2 × (width + depth). */
        public int textureWidth() { return (int) Math.ceil(2 * (this.width() + this.depth()) - 1e-6); }

        /** Texture pixels down its faces take: depth + height. */
        public int textureHeight() { return (int) Math.ceil(this.depth() + this.height() - 1e-6); }

        Box mirrored() { return new Box(-this.x1, this.y0, this.z0, -this.x0, this.y1, this.z1, this.shade, this.u, this.v); }
    }

    /** A part: placed at (x, y, z) in its parent and turned (degrees) about z, then y, then x, as the game turns parts. */
    public record Piece(double x, double y, double z, double xRot, double yRot, double zRot, List<Box> boxes, List<Piece> children) {
        /** Mirrored across x = 0: the left plate from the right one. */
        public Piece mirrored() {
            return new Piece(-this.x, this.y, this.z, this.xRot, -this.yRot, -this.zRot,
                    this.boxes.stream().map(Box::mirrored).toList(), this.children.stream().map(Piece::mirrored).toList());
        }

        /** This piece's boxes and all its children's, parents first. */
        public List<Box> allBoxes() {
            var all = new ArrayList<>(this.boxes);
            for (var child : this.children)
                all.addAll(child.allBoxes());
            return all;
        }

        private Piece frozen() {
            return new Piece(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot, List.copyOf(this.boxes),
                    this.children.stream().map(Piece::frozen).toList());
        }
    }

    private static final ShoulderPlateShape INSTANCE = new ShoulderPlateShape();

    private final Piece right;
    private final List<Box> boxes;
    private final int textureHeight;

    private ShoulderPlateShape() {
        var builder = new Builder();
        var frames = new ArrayList<double[]>();
        var profile = profile(builder, frames);
        var sides = sides(builder, frames);
        this.right = new Piece(0, 0, 0, 0, 0, 0, List.of(), List.of(profile, sides)).frozen();
        this.boxes = List.copyOf(builder.boxes);
        int height = 16;
        while (height < builder.usedHeight())
            height *= 2;
        this.textureHeight = height;
    }

    public static ShoulderPlateShape get() {
        return INSTANCE;
    }

    /** The right shoulder's plate. */
    public Piece right() {
        return this.right;
    }

    /** Every box, in the order they were made (and packed into the texture). */
    public List<Box> boxes() {
        return this.boxes;
    }

    public int textureHeight() {
        return this.textureHeight;
    }

    // --- the profile ---------------------------------------------------------------------------------------------------

    /** The strips, each a child of the last; records each strip's frame (its space in the arm's) in {@code frames}. */
    private static Piece profile(Builder builder, List<double[]> frames) {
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
                double tf = Math.min(t, before.thick() / 2), hf = Math.min(strip.half(), before.half());
                var filler = piece(0, 0, 0, 0, 0, -strip.bend() / 2);
                filler.boxes().add(builder.box(-tf, -tf, -hf, tf, tf, hf, (strip.shade() + before.shade()) / 2));
                here.children().add(filler);
            }
            if (strip.rolled())
                here.boxes().add(builder.box(-strip.width() - 0.4, -t - 0.35, -strip.half() - 0.05, -strip.width() + 0.4, t + 0.05,
                        strip.half() + 0.05, ROLL_SHADE));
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
    private static Piece sides(Builder builder, List<double[]> frames) {
        var sides = piece(0, 0, 0, 0, 0, 0);
        var top = centreLine(frames, 0, 2);
        var drop = centreLine(frames, 2, 4);
        double x0 = frames.get(0)[3];
        double capBottom = end(frames, 3)[1];
        // the cap's side plate: columns from the neck out to the arm's side, under the top plates
        for (double x = x0; x > ARM_OUTSIDE + 1e-6; x -= STEP) {
            double xa = Math.max(x - STEP, ARM_OUTSIDE);
            side(sides, builder, xa, lowestY(top, (x + xa) / 2), x, capBottom, SIDE_SHADE, 0);
        }
        // and rows beside the arm, out to the plate going down it
        for (double y = lowestY(top, ARM_OUTSIDE) - 0.3; y < capBottom - 1e-6; y += STEP) {
            double yb = Math.min(y + STEP, capBottom), inside = innerX(drop, (y + yb) / 2);
            if (inside > -100)
                side(sides, builder, inside, y, ARM_OUTSIDE + 0.01, yb, SIDE_SHADE, 0);
        }
        side(sides, builder, x0, capBottom - EDGE, end(frames, 3)[0], capBottom, ROLL_SHADE, PROUD);
        // the lames, strips 4-5 and 6-7, each a band from its strip in to the plate's inner end
        double above = capBottom;
        for (int lame = 0; lame < 2; lame++) {
            int first = 4 + 2 * lame;
            var line = centreLine(frames, first, first + 2);
            double bottom = end(frames, first + 1)[1], shade = PROFILE[first].shade();
            for (double y = above - 0.3; y < bottom - 1e-6; y += STEP) {
                double yb = Math.min(y + STEP, bottom), inside = innerX(line, (y + yb) / 2);
                if (inside > -100)
                    side(sides, builder, inside, y, x0, yb, shade, 0);
            }
            side(sides, builder, x0, bottom - EDGE, end(frames, first + 1)[0], bottom, ROLL_SHADE, PROUD);
            above = bottom;
        }
        return sides;
    }

    /** A plate on both the front and the back, standing {@code proud} out beyond the side plates. */
    private static void side(Piece sides, Builder builder, double xa, double ya, double xb, double yb, double shade, double proud) {
        for (int side = -1; side <= 1; side += 2) {
            double z0 = side < 0 ? -SIDE_OUT - proud : SIDE_IN, z1 = side < 0 ? -SIDE_IN : SIDE_OUT + proud;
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
        return new Piece(x, y, z, xRot, yRot, zRot, new ArrayList<>(), new ArrayList<>());
    }

    // --- helpers -------------------------------------------------------------------------------------------------------

    /** Makes boxes, giving each a patch of the texture: left to right in rows, a new row when one is full. */
    private static final class Builder {
        private final List<Box> boxes = new ArrayList<>();
        private int u;
        private int v;
        private int rowHeight;

        Box box(double x0, double y0, double z0, double x1, double y1, double z1, double shade) {
            var unplaced = new Box(x0, y0, z0, x1, y1, z1, shade, 0, 0);
            int w = unplaced.textureWidth(), h = unplaced.textureHeight();
            if (w > TEXTURE_WIDTH)
                throw new IllegalStateException("box too wide for the texture: " + unplaced);
            if (this.u + w > TEXTURE_WIDTH) {
                this.u = 0;
                this.v += this.rowHeight;
                this.rowHeight = 0;
            }
            var box = new Box(x0, y0, z0, x1, y1, z1, shade, this.u, this.v);
            this.u += w;
            this.rowHeight = Math.max(this.rowHeight, h);
            this.boxes.add(box);
            return box;
        }

        int usedHeight() {
            return this.v + this.rowHeight;
        }
    }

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
