package com.mysticalagricultureexpanded.feature.armor.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What this mod's additions to worn armor are built of: boxes in pixels, grouped in parts placed and turned as the game
 * places model parts, each box with a patch of the texture to itself, {@link Box#textureWidth()} by
 * {@link Box#textureHeight()}. A box's {@link Box#shade()} is where it sits on its armor's colour ramp, darkest 0 to
 * brightest 6, which the texture is painted from.
 */
public final class ArmorPieces {
    private ArmorPieces() { }

    /**
     * A shape: its boxes, packed into a texture this wide and tall, in pixels. The texture is painted at
     * {@link #texelsPerPixel()} texels a pixel, so details can be finer than a pixel.
     */
    public interface Shape {
        List<Box> boxes();

        int textureWidth();

        int textureHeight();

        default int texelsPerPixel() {
            return 1;
        }

        /**
         * Boxes painted as a row of mail links, a pixel long each with a dark gap at its end, rather than a pixel at a
         * time; each with how far along, in links, its row is shifted.
         */
        default Map<Box, Double> linkRows() {
            return Map.of();
        }
    }

    /**
     * A shade spread out from 4.4, so a piece's shading reads against MA's armor, but never darker than 1.8;
     * highlights kept.
     */
    static double contrast(double shade) {
        return shade >= 5.6 ? shade : Math.max(1.8, 1.5 * shade - 2.8);
    }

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
        /** A piece to build on: its boxes and children can be added to until it's {@link #frozen()}. */
        static Piece at(double x, double y, double z, double xRot, double yRot, double zRot) {
            return new Piece(x, y, z, xRot, yRot, zRot, new ArrayList<>(), new ArrayList<>());
        }

        /** Mirrored across x = 0: the left side's from the right one's. */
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

        /** This piece and its children, no longer changeable. */
        Piece frozen() {
            return new Piece(this.x, this.y, this.z, this.xRot, this.yRot, this.zRot, List.copyOf(this.boxes),
                    this.children.stream().map(Piece::frozen).toList());
        }
    }

    /** Adds a piece and its children as model parts, its boxes as cubes; mirrored ones get mirrored texture, as vanilla's left arm. */
    static void define(PartDefinition parent, String name, Piece piece, boolean mirrored) {
        var cubes = CubeListBuilder.create().mirror(mirrored);
        for (var box : piece.boxes())
            cubes.texOffs(box.u(), box.v()).addBox((float) box.x0(), (float) box.y0(), (float) box.z0(),
                    (float) box.width(), (float) box.height(), (float) box.depth());
        var pose = PartPose.offsetAndRotation((float) piece.x(), (float) piece.y(), (float) piece.z(),
                (float) Math.toRadians(piece.xRot()), (float) Math.toRadians(piece.yRot()), (float) Math.toRadians(piece.zRot()));
        var part = parent.addOrReplaceChild(name, cubes, pose);
        for (int i = 0; i < piece.children().size(); i++)
            define(part, "piece" + i, piece.children().get(i), mirrored);
    }

    /** Makes boxes, giving each a patch of the texture: left to right in rows, a new row when one is full. */
    static final class Packer {
        private final int width;
        private final List<Box> boxes = new ArrayList<>();
        private int u;
        private int v;
        private int rowHeight;

        Packer(int width) {
            this.width = width;
        }

        Box box(double x0, double y0, double z0, double x1, double y1, double z1, double shade) {
            var unplaced = new Box(x0, y0, z0, x1, y1, z1, shade, 0, 0);
            int w = unplaced.textureWidth(), h = unplaced.textureHeight();
            if (w > this.width)
                throw new IllegalStateException("box too wide for the texture: " + unplaced);
            if (this.u + w > this.width) {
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

        /** The boxes made so far, in order. */
        List<Box> boxes() {
            return List.copyOf(this.boxes);
        }

        /** The texture's height: the smallest power of two from 16 up that holds every patch. */
        int textureHeight() {
            int height = 16;
            while (height < this.v + this.rowHeight)
                height *= 2;
            return height;
        }
    }

    /**
     * Builds a shape on one texture: boxes in their shades (spread by {@link #contrast}), layers with cut corners and
     * strips along paths.
     */
    static final class Builder {
        /** How far the second box of a layer is inset top and bottom, so their tops and bottoms aren't in one plane. */
        private static final double LAYER_INSET = 0.06;
        /** How much narrower every other segment of a strip is, so where neighbours overlap their sides aren't in one plane. */
        private static final double STRIP_NARROWER = 0.06;

        private final Packer packer;

        Builder(int textureWidth) {
            this.packer = new Packer(textureWidth);
        }

        /** Adds a box to {@code piece}, and returns it. */
        Box box(Piece piece, double x0, double y0, double z0, double x1, double y1, double z1, double shade) {
            var box = this.packer.box(x0, y0, z0, x1, y1, z1, contrast(shade));
            piece.boxes().add(box);
            return box;
        }

        /**
         * A layer round x = cx, from y0 to y1, half-widths rx across and rz front to back, its upright corners cut off
         * by {@code cut}: two crossed boxes, the second a little darker.
         */
        void layer(Piece piece, double cx, double y0, double y1, double rx, double rz, double cut, double shade) {
            this.box(piece, cx - rx, y0, -rz + cut, cx + rx, y1, rz - cut, shade);
            this.box(piece, cx - rx + cut, y0 + LAYER_INSET, -rz, cx + rx - cut, y1 - LAYER_INSET, rz, shade - 0.15);
        }

        /**
         * A raised strip at x along a path of {y, z} points, half-width hw, standing {@code proud} out of it, with a
         * bright ridge along it when {@code ridged}. A segment per stretch, turned so its -y faces out: on a path
         * running up the front of something, or down its back.
         */
        void strip(Piece parent, double x, double hw, double proud, double shade, List<double[]> path, boolean ridged) {
            for (int i = 0; i + 1 < path.size(); i++) {
                double[] a = path.get(i), b = path.get(i + 1);
                double dy = b[0] - a[0], dz = b[1] - a[1], length = Math.hypot(dy, dz);
                if (length < 1e-6)
                    continue;
                var segment = Piece.at(x, a[0], a[1], Math.toDegrees(Math.atan2(-dy, dz)), 0, 0);
                double w = i % 2 == 0 ? hw : hw - STRIP_NARROWER;
                this.box(segment, -w, -proud, -0.12, w, 0.05, length + 0.12, shade);
                if (ridged)
                    this.box(segment, -w * 0.4, -proud - 0.2, -0.05, w * 0.4, -proud + 0.05, length + 0.05, shade + 1.0);
                parent.children().add(segment);
            }
        }

        /** A piece built on the right side and its mirror image on the left, both added to {@code parent}. */
        static void both(Piece parent, Piece right) {
            parent.children().add(right);
            parent.children().add(right.mirrored());
        }

        /** The boxes made so far, in order. */
        List<Box> boxes() {
            return this.packer.boxes();
        }

        int textureHeight() {
            return this.packer.textureHeight();
        }
    }
}
