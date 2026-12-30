package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.client.ArmorPieces.Box;
import com.mysticalagricultureexpanded.client.ArmorPieces.Piece;

import java.util.List;

/**
 * The shape of the Awakened Supremium helmet's horns, in the head's model space: pixels, +y down, the face towards -z,
 * the wearer's right at -x. The helmet spans x -5..5, y -9..1, z -5..5 there. The left horns are the mirror image.
 * <p>
 * Each side has a big horn and a small one. The big horn starts as a flat root on the side of the helmet at the temple,
 * then over the top corner thickens into a round horn whose outer edge stays upright, just inside the helmet's side, so
 * from the front it is the item's point. Seen from the side it sweeps up and back, turning about its length so a ridge
 * winds round it one and a half times, with raised rings along it. The small horn comes out of the big one's underside,
 * its root hidden inside it, and sweeps back under it, ringed and twisted the same way.
 * <p>
 * Each horn is built along a path, a Bezier curve in (y, z), of {@value #SEGMENTS} segments, each turned up and back
 * (about x), so it stays square to the front but for the slight roll that keeps its faces out of its neighbours' planes. A
 * segment is two crossed boxes, which round it off. Its boxes and their shades are as {@link ArmorPieces} describes.
 */
public final class HelmetHornShape implements ArmorPieces.Shape {
    public static final int TEXTURE_WIDTH = 64;
    static final int SEGMENTS = 28;

    /**
     * A horn: its path's Bezier points as {y, z}; its half-widths across (x) and front to back at the root and where it
     * is first round; its outer edge (x) at the root and once round; the height from which it rounds off; and how far
     * it's rolled about its length, in degrees, so its faces aren't in one plane with the other horn's.
     */
    private record Horn(double[][] path, double rootX, double rootY, double baseX, double baseY, double lowEdge, double highEdge,
                        double roundFrom, double roll) {
        /** How round the horn is at height y: 0 for the flat root, 1 once it's over the top of the head. */
        double round(double y) {
            return clamp((this.roundFrom - y) / ROUND_OVER);
        }

        /** The outer edge seen from the front at height y. */
        double edge(double y) {
            return lerp(this.lowEdge, this.highEdge, clamp((this.roundFrom - y) / EDGE_OVER));
        }

        /** The half-widths at u along the horn and height y: {across (x), front to back}, tapering to the tip. */
        double[] half(double u, double y) {
            double f = Math.max(0, (u - TAPER_FROM) / (1 - TAPER_FROM)), t = this.round(y);
            return new double[] { lerp(this.rootX, lerp(this.baseX, TIP, f), t), lerp(this.rootY, lerp(this.baseY, TIP, f), t) };
        }
    }

    /** The big horn, from the temple up over the top corner and back. */
    private static final Horn BIG = new Horn(new double[][] { { -6.0, -4.0 }, { -9.4, -2.6 }, { -12.8, 0.4 }, { -14.0, 6.4 } },
            0.6, 1.1, 2.0, 1.4, -5.75, -4.4, -9.35, 0);
    /** The small horn, from inside the big one's underside back under it: round all along, its outer edge in one line. */
    private static final Horn SMALL = new Horn(new double[][] { { -9.9, -1.4 }, { -9.7, 1.2 }, { -9.9, 3.6 }, { -10.6, 5.4 } },
            0.62, 0.55, 0.62, 0.55, -4.3, -4.3, Double.POSITIVE_INFINITY, 1.0);
    /** The root rounds off over this height, and its outer edge moves in over this one. */
    private static final double ROUND_OVER = 0.7, EDGE_OVER = 1.6;
    /** Where along it a horn starts to taper, and its half-width at the tip. */
    private static final double TAPER_FROM = 0.35, TIP = 0.2;
    /** How far the ridge turns round the horn from where it's round to the tip, in degrees. */
    private static final double TWIST = 540;
    /** How far the rings stand out, and how long they are. */
    private static final double RING_PROUD = 0.12, RING_WIDTH = 0.3;
    /**
     * Faces in one plane flicker as they fight over which is in front, so none are: every other segment is rolled this
     * many degrees about its length, the rings the other way, and the ridge kept this far off square to all of them.
     */
    private static final double ROLL = 2.0, OFF_SQUARE = 4.0;
    /** The shade at the root and once round, and how much brighter the horn gets towards its tip. */
    private static final double ROOT_SHADE = 5.0, ROUND_SHADE = 4.3, TIP_BRIGHTER = 1.2;

    private static final HelmetHornShape INSTANCE = new HelmetHornShape();

    private final Piece right;
    private final List<Box> boxes;
    private final int textureHeight;

    private HelmetHornShape() {
        var packer = new ArmorPieces.Packer(TEXTURE_WIDTH);
        this.right = new Piece(0, 0, 0, 0, 0, 0, List.of(), List.of(horn(BIG, packer), horn(SMALL, packer))).frozen();
        this.boxes = packer.boxes();
        this.textureHeight = packer.textureHeight();
    }

    public static HelmetHornShape get() {
        return INSTANCE;
    }

    /** The right side's horns. */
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

    /** A horn as a piece per segment, each placed at its start on the path and turned to run along it (its +z). */
    private static Piece horn(Horn horn, ArmorPieces.Packer packer) {
        int n = SEGMENTS;
        var points = new double[n + 1][];
        // where along it the horn is first round: its ridge and rings start there, and it brightens from there on
        double roundAt = 1;
        for (int i = 0; i <= n; i++) {
            double u = (double) i / n, y = bezier(horn.path(), 0, u), z = bezier(horn.path(), 1, u);
            points[i] = new double[] { horn.edge(y) + horn.half(u, y)[0], y, z };
            if (horn.round(y) >= 1 && u < roundAt)
                roundAt = u;
        }
        var root = Piece.at(0, 0, 0, 0, 0, 0);
        for (int i = 0; i < n; i++) {
            double[] from = points[i], to = points[i + 1];
            double dy = to[1] - from[1], dz = to[2] - from[2], length = Math.sqrt(dy * dy + dz * dz);
            double u = (i + 0.5) / n, y = (from[1] + to[1]) / 2, round = horn.round(y);
            double[] half = horn.half(u, y);
            boolean ringed = round >= 1 && i < n - 2 && i % 2 == 0;
            // every other segment rolled a little about its length, so its sides and its neighbours' aren't in one plane
            double roll = horn.roll() + (i % 2 == 1 ? ROLL : 0), hx = half[0], hy = half[1], along = Math.max(0, (u - roundAt) / (1 - roundAt));
            double shade = lerp(ROOT_SHADE, ROUND_SHADE, round) + TIP_BRIGHTER * along;
            var segment = Piece.at(from[0], from[1], from[2], Math.toDegrees(Math.atan2(-dy, dz)), 0, roll);
            // two crossed boxes, a little longer than the segment so neighbours overlap, their ends apart
            segment.boxes().add(packer.box(-hx, -hy * 0.72, -0.1, hx, hy * 0.72, length + 0.1, contrast(shade - 0.3)));
            segment.boxes().add(packer.box(-hx * 0.72, -hy, -0.04, hx * 0.72, hy, length + 0.04, contrast(shade - 0.45)));
            if (round >= 1 && i < n - 2)
                ridge(segment, packer, hx, hy, length, TWIST * along, TWIST / ((1 - roundAt) * n), roll, shade);
            if (ringed)
                ring(segment, packer, hx, hy, length, shade);
            root.children().add(segment);
        }
        return root;
    }

    /** The ridge along a segment, in two halves, each turned (about the segment's length) as far as it has wound there. */
    private static void ridge(Piece segment, ArmorPieces.Packer packer, double hx, double hy, double length, double turn, double step,
                              double roll, double shade) {
        double width = Math.max(0.1, Math.min(hx, hy) * 0.35), height = Math.min(0.25, Math.min(hx, hy) * 0.3);
        for (int half = 0; half < 2; half++) {
            double z0 = half == 0 ? -0.07 : length * 0.5 - 0.04, z1 = half == 0 ? length * 0.5 + 0.04 : length + 0.07;
            var turned = Piece.at(0, 0, 0, 0, 0, offSquare(turn + half * step / 2) - roll);
            turned.boxes().add(packer.box(-width, -hy - height, z0, width, -hy + 0.05, z1, contrast(shade + 1.0)));
            segment.children().add(turned);
        }
    }

    /** A raised ring round a segment, two crossed boxes standing a little proud of it, rolled the other way to the odd segments. */
    private static void ring(Piece segment, ArmorPieces.Packer packer, double hx, double hy, double length, double shade) {
        // no longer than the segment, so its ends aren't in one plane with the segment's
        double width = Math.min(RING_WIDTH, length), z0 = (length - width) / 2, z1 = z0 + width;
        var ring = Piece.at(0, 0, 0, 0, 0, -ROLL);
        segment.children().add(ring);
        ring.boxes().add(packer.box(-hx - RING_PROUD, -hy * 0.72 - RING_PROUD, z0, hx + RING_PROUD, hy * 0.72 + RING_PROUD, z1,
                contrast(shade + 0.6)));
        ring.boxes().add(packer.box(-hx * 0.72 - RING_PROUD, -hy - RING_PROUD, z0 + 0.04, hx * 0.72 + RING_PROUD, hy + RING_PROUD,
                z1 - 0.04, contrast(shade + 0.6)));
    }

    /** An angle turned off a right angle if it's within {@link #OFF_SQUARE} of one, so the ridge's faces aren't square to the horn's. */
    private static double offSquare(double degrees) {
        double off = Math.floorMod(Math.round(degrees * 1000), 90_000) / 1000.0;
        return off < OFF_SQUARE ? degrees + OFF_SQUARE - off : off > 90 - OFF_SQUARE ? degrees - (off - (90 - OFF_SQUARE)) : degrees;
    }

    /** A shade spread out from 4.4, so the horn's shading reads against the helmet, but never darker than 1.8; highlights kept. */
    private static double contrast(double shade) {
        return shade >= 5.6 ? shade : Math.max(1.8, 1.5 * shade - 2.8);
    }

    private static double bezier(double[][] path, int axis, double u) {
        double v = 1 - u;
        return v * v * v * path[0][axis] + 3 * u * v * v * path[1][axis] + 3 * u * u * v * path[2][axis] + u * u * u * path[3][axis];
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double clamp(double t) {
        return Math.max(0, Math.min(1, t));
    }
}
