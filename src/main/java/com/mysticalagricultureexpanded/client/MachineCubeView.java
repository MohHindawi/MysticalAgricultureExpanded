package com.mysticalagricultureexpanded.client;

import com.mysticalagricultureexpanded.lib.sides.MachineSides;
import com.mysticalagricultureexpanded.lib.sides.RelativeSide;
import com.mysticalagricultureexpanded.lib.sides.SideMode;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The machine as it looks in the world, turned in 3D on the {@link SidesScreen}, each side tinted in the color of its
 * mode with the mode's letter on it. Dragging with the left button turns it; left-clicking a side picks its next mode,
 * right-clicking its previous one.
 * <p>
 * Drawn without depth: the faces facing away are left out and the rest drawn from back to front, which is enough for a
 * block.
 */
final class MachineCubeView extends AbstractWidget {
    /** What the view shows and changes. */
    interface Sides {
        SideMode mode(RelativeSide side);

        void cycle(RelativeSide side, boolean back);
    }

    /** How far the machine turns per pixel dragged, in radians. */
    private static final float DRAG_SPEED = 0.015F;
    /** How far the mouse may move between press and release for it to still be a click. */
    private static final double CLICK_SLOP = 3;
    private static final float MAX_PITCH = 1.5F;
    /** Turned a little from its front, and seen a little from above, so three sides show. */
    private static final float START_YAW = (float) Math.toRadians(-35);
    private static final float START_PITCH = (float) Math.toRadians(25);
    /** How much of the view the machine takes across, at its widest. */
    private static final float SCALE = 0.9F;
    private static final Vector3fc LIGHT = new Vector3f(0.3F, 0.8F, 0.55F).normalize();
    private static final float AMBIENT = 0.55F;
    private static final int TINT_ALPHA = 0x80;
    private static final int HOVER_COLOR = 0x50FFFFFF;
    /** Letters only go on sides turned at least this much toward the viewer, so they don't float off edge-on ones. */
    private static final float LETTER_MIN_FACING = 0.3F;

    private static final Component TITLE = Component.translatable("gui.mysticalagricultureexpanded.sides");
    private static final Component HINT = Component.translatable("gui.mysticalagricultureexpanded.sides.hint")
            .withStyle(ChatFormatting.DARK_GRAY);

    private final BlockEntity tile;
    private final Sides sides;
    private final Matrix3f rotation = new Matrix3f();
    private float yaw;
    private float pitch = START_PITCH;

    private boolean pressed;
    private boolean dragged;
    private double pressX;
    private double pressY;

    private @Nullable BlockState modelState;
    private List<BakedQuad> quads = List.of();

    MachineCubeView(int x, int y, int width, int height, BlockEntity tile, Sides sides) {
        super(x, y, width, height, TITLE);
        this.tile = tile;
        this.sides = sides;
        this.yaw = frontYaw(this.facing()) + START_YAW;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float a) {
        this.updateRotation();

        gfx.enableScissor(this.getX(), this.getY(), this.getRight(), this.getBottom());
        this.drawModel(gfx);

        var hovered = this.isHovered() && !this.dragged ? this.faceAt(mouseX, mouseY) : null;
        this.drawSides(gfx, hovered);
        gfx.disableScissor();

        if (this.isHovered() && !this.dragged)
            gfx.setTooltipForNextFrame(Minecraft.getInstance().font, this.tooltip(hovered), Optional.empty(), mouseX, mouseY);
    }

    @Override
    protected boolean isValidClickButton(MouseButtonInfo buttonInfo) {
        return buttonInfo.button() == 0 || buttonInfo.button() == 1;
    }

    /** Only picking a mode clicks, not pressing to turn it. */
    @Override
    public void playDownSound(SoundManager soundManager) { }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1) {
            this.cycleAt(event.x(), event.y(), true);
            return;
        }

        this.pressed = true;
        this.dragged = false;
        this.pressX = event.x();
        this.pressY = event.y();
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
        if (!this.pressed || event.button() != 0)
            return;

        if (!this.dragged && Math.abs(event.x() - this.pressX) + Math.abs(event.y() - this.pressY) < CLICK_SLOP)
            return;

        this.dragged = true;
        this.yaw += (float) dx * DRAG_SPEED;
        this.pitch = Mth.clamp(this.pitch + (float) dy * DRAG_SPEED, -MAX_PITCH, MAX_PITCH);
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        if (event.button() != 0)
            return;

        if (this.pressed && !this.dragged)
            this.cycleAt(event.x(), event.y(), false);

        this.pressed = false;
        this.dragged = false;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, TITLE);
        output.add(NarratedElementType.USAGE, HINT);
    }

    private Direction facing() {
        return MachineSides.facing(this.tile.getBlockState());
    }

    private void cycleAt(double mouseX, double mouseY, boolean back) {
        this.updateRotation();

        var face = this.faceAt(mouseX, mouseY);
        if (face == null)
            return;

        this.sides.cycle(RelativeSide.of(face, this.facing()), back);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private List<Component> tooltip(@Nullable Direction face) {
        if (face == null)
            return List.of(TITLE, HINT);

        var side = RelativeSide.of(face, this.facing());
        var mode = this.sides.mode(side);
        var name = mode.color() == 0 ? mode.displayName().copy().withStyle(ChatFormatting.GRAY)
                : mode.displayName().copy().withColor(mode.color() & 0xFFFFFF);

        return List.of(
                side.displayName(this.facing()).copy().append(": ").append(name),
                mode.description().copy().withStyle(ChatFormatting.GRAY),
                HINT
        );
    }

    /** The model's quads that face the viewer, from back to front. */
    private void drawModel(GuiGraphicsExtractor gfx) {
        record Projected(BakedQuad quad, float[] xy, float depth, float brightness) { }

        var projected = new ArrayList<Projected>();
        var vertex = new Vector3f();

        for (var quad : this.quads()) {
            var normal = this.rotate(quad.direction(), vertex);
            if (normal.z() <= 0)
                continue;

            var brightness = quad.materialInfo().shade() ? AMBIENT + (1 - AMBIENT) * Math.max(0, normal.dot(LIGHT)) : 1;
            var xy = new float[8];
            var depth = 0F;

            for (int i = 0; i < 4; i++) {
                var position = quad.position(i);
                this.project(position.x(), position.y(), position.z(), vertex);
                xy[i * 2] = this.screenX(vertex);
                xy[i * 2 + 1] = this.screenY(vertex);
                depth += vertex.z();
            }

            projected.add(new Projected(quad, xy, depth, brightness));
        }

        projected.sort(Comparator.comparingDouble(Projected::depth));

        for (var face : projected) {
            var uv = new float[8];
            for (int i = 0; i < 4; i++) {
                var packed = face.quad().packedUV(i);
                uv[i * 2] = UVPair.unpackU(packed);
                uv[i * 2 + 1] = UVPair.unpackV(packed);
            }

            GuiQuad.textured(gfx, face.quad().materialInfo().sprite(), face.xy(), uv, ARGB.scaleRGB(0xFFFFFFFF, face.brightness()));
        }
    }

    /** The modes' tints and letters over the block's faces that face the viewer. */
    private void drawSides(GuiGraphicsExtractor gfx, @Nullable Direction hovered) {
        var font = Minecraft.getInstance().font;
        var facing = this.facing();
        var vertex = new Vector3f();

        for (var face : Direction.values()) {
            var facingViewer = this.rotate(face, vertex).z();
            if (facingViewer <= 0)
                continue;

            var xy = this.faceCorners(face);
            var mode = this.sides.mode(RelativeSide.of(face, facing));

            if (mode.color() != 0)
                GuiQuad.colored(gfx, xy, ARGB.color(TINT_ALPHA, ARGB.red(mode.color()), ARGB.green(mode.color()), ARGB.blue(mode.color())));
            if (face == hovered)
                GuiQuad.colored(gfx, xy, HOVER_COLOR);

            if (!mode.letter().isEmpty() && facingViewer >= LETTER_MIN_FACING) {
                this.project(0.5F + face.getStepX() * 0.5F, 0.5F + face.getStepY() * 0.5F, 0.5F + face.getStepZ() * 0.5F, vertex);
                gfx.centeredText(font, mode.letter(), Math.round(this.screenX(vertex)), Math.round(this.screenY(vertex)) - font.lineHeight / 2,
                        0xFFFFFFFF);
            }
        }
    }

    /** The block face under the mouse, of those facing the viewer. */
    private @Nullable Direction faceAt(double mouseX, double mouseY) {
        var normal = new Vector3f();

        for (var face : Direction.values()) {
            if (this.rotate(face, normal).z() > 0 && contains(this.faceCorners(face), (float) mouseX, (float) mouseY))
                return face;
        }

        return null;
    }

    /** The screen corners of one of the block's faces, in order around it. */
    private float[] faceCorners(Direction face) {
        var axes = Arrays.stream(Direction.Axis.values()).filter(axis -> axis != face.getAxis()).toList();
        var first = axes.get(0);
        var second = axes.get(1);
        float[][] signs = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

        var xy = new float[8];
        var vertex = new Vector3f();

        for (int i = 0; i < 4; i++) {
            var corner = new float[] {
                    0.5F + face.getStepX() * 0.5F,
                    0.5F + face.getStepY() * 0.5F,
                    0.5F + face.getStepZ() * 0.5F
            };
            corner[first.ordinal()] += signs[i][0] * 0.5F;
            corner[second.ordinal()] += signs[i][1] * 0.5F;

            this.project(corner[0], corner[1], corner[2], vertex);
            xy[i * 2] = this.screenX(vertex);
            xy[i * 2 + 1] = this.screenY(vertex);
        }

        return xy;
    }

    /** Whether a point is inside a convex shape: on the same side of each of its edges. */
    private static boolean contains(float[] xy, float x, float y) {
        var sign = 0;

        for (int i = 0; i < 4; i++) {
            var j = (i + 1) % 4;
            var cross = (xy[j * 2] - xy[i * 2]) * (y - xy[i * 2 + 1]) - (xy[j * 2 + 1] - xy[i * 2 + 1]) * (x - xy[i * 2]);
            var side = (int) Math.signum(cross);

            if (side == 0)
                continue;
            if (sign != 0 && side != sign)
                return false;

            sign = side;
        }

        return true;
    }

    /** The machine's model's quads, all of them, collected again when its state changes (it lights up, say). */
    private List<BakedQuad> quads() {
        var state = this.tile.getBlockState();
        var level = Minecraft.getInstance().level;

        if (state != this.modelState && level != null) {
            var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
            var parts = new ArrayList<BlockStateModelPart>();
            model.collectParts(level, this.tile.getBlockPos(), state, RandomSource.create(state.getSeed(this.tile.getBlockPos())), parts);

            this.quads = parts.stream()
                    .flatMap(part -> Stream.concat(Stream.of(Direction.values()), Stream.of((Direction) null))
                            .flatMap(direction -> part.getQuads(direction).stream()))
                    .toList();
            this.modelState = state;
        }

        return this.quads;
    }

    private void updateRotation() {
        this.rotation.identity().rotateX(this.pitch).rotateY(this.yaw);
    }

    /** A point of the block, from its corner at 0 to its corner at 1, turned the way it's being looked at. */
    private void project(float x, float y, float z, Vector3f out) {
        this.rotation.transform(out.set(x - 0.5F, y - 0.5F, z - 0.5F));
    }

    private Vector3f rotate(Direction direction, Vector3f out) {
        return this.rotation.transform(out.set(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
    }

    private float scale() {
        return Math.min(this.getWidth(), this.getHeight()) * SCALE / (float) Math.sqrt(3);
    }

    private float screenX(Vector3fc point) {
        return this.getX() + this.getWidth() / 2F + point.x() * this.scale();
    }

    private float screenY(Vector3fc point) {
        return this.getY() + this.getHeight() / 2F - point.y() * this.scale();
    }

    /** The turn that brings a machine's front toward the viewer, who looks along negative z. */
    private static float frontYaw(Direction facing) {
        return (float) Mth.atan2(-facing.getStepX(), facing.getStepZ());
    }
}
