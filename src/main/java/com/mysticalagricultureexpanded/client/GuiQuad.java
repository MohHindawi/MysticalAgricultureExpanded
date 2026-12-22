package com.mysticalagricultureexpanded.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

/**
 * A four-cornered shape of any form on the screen, textured or a flat color, which vanilla's GUI drawing only does as
 * upright rectangles. Used for the faces of the machine turned in 3D on the {@link SidesScreen}.
 */
final class GuiQuad implements GuiElementRenderState {
    private final RenderPipeline pipeline;
    private final TextureSetup textureSetup;
    private final Matrix3x2fc pose;
    /** The corners' x and y, in the order they're drawn. */
    private final float[] xy;
    /** The corners' texture u and v, or null for a flat color. */
    private final float @Nullable [] uv;
    private final int color;
    private final @Nullable ScreenRectangle scissorArea;
    private final @Nullable ScreenRectangle bounds;

    private GuiQuad(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose, float[] xy, float @Nullable [] uv,
                    int color, @Nullable ScreenRectangle scissorArea) {
        this.pipeline = pipeline;
        this.textureSetup = textureSetup;
        this.pose = pose;
        this.color = color;
        this.scissorArea = scissorArea;

        // Drawn the way round vanilla's rectangles are, whichever way round the corners were given
        if (signedArea(xy) > 0) {
            this.xy = reversed(xy);
            this.uv = uv == null ? null : reversed(uv);
        } else {
            this.xy = xy;
            this.uv = uv;
        }

        this.bounds = bounds(this.xy, pose, scissorArea);
    }

    /** Draws a part of a block atlas sprite, its corners at {@code xy} and their texture coordinates at {@code uv}. */
    static void textured(GuiGraphicsExtractor gfx, TextureAtlasSprite sprite, float[] xy, float[] uv, int color) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(sprite.atlasLocation());
        var setup = TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler());
        gfx.submitGuiElementRenderState(new GuiQuad(RenderPipelines.GUI_TEXTURED, setup, new Matrix3x2f(gfx.pose()), xy, uv, color,
                gfx.peekScissorStack()));
    }

    /** Fills the shape with {@code xy} as its corners, ARGB. */
    static void colored(GuiGraphicsExtractor gfx, float[] xy, int color) {
        gfx.submitGuiElementRenderState(new GuiQuad(RenderPipelines.GUI, TextureSetup.noTexture(), new Matrix3x2f(gfx.pose()), xy, null,
                color, gfx.peekScissorStack()));
    }

    @Override
    public void buildVertices(VertexConsumer consumer) {
        for (int i = 0; i < 4; i++) {
            var vertex = consumer.addVertexWith2DPose(this.pose, this.xy[i * 2], this.xy[i * 2 + 1]);
            if (this.uv != null)
                vertex = vertex.setUv(this.uv[i * 2], this.uv[i * 2 + 1]);

            vertex.setColor(this.color);
        }
    }

    @Override
    public RenderPipeline pipeline() {
        return this.pipeline;
    }

    @Override
    public TextureSetup textureSetup() {
        return this.textureSetup;
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return this.scissorArea;
    }

    @Override
    public @Nullable ScreenRectangle bounds() {
        return this.bounds;
    }

    /** Positive when the corners go round clockwise on the screen (whose y goes down). */
    private static float signedArea(float[] xy) {
        var area = 0F;
        for (int i = 0; i < 4; i++) {
            var j = (i + 1) % 4;
            area += xy[i * 2] * xy[j * 2 + 1] - xy[j * 2] * xy[i * 2 + 1];
        }

        return area;
    }

    private static float[] reversed(float[] pairs) {
        var result = new float[pairs.length];
        for (int i = 0; i < 4; i++) {
            var from = (4 - i) % 4;
            result[i * 2] = pairs[from * 2];
            result[i * 2 + 1] = pairs[from * 2 + 1];
        }

        return result;
    }

    private static @Nullable ScreenRectangle bounds(float[] xy, Matrix3x2fc pose, @Nullable ScreenRectangle scissorArea) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            minX = Math.min(minX, xy[i * 2]);
            maxX = Math.max(maxX, xy[i * 2]);
            minY = Math.min(minY, xy[i * 2 + 1]);
            maxY = Math.max(maxY, xy[i * 2 + 1]);
        }

        int x = Mth.floor(minX), y = Mth.floor(minY);
        var bounds = new ScreenRectangle(x, y, Mth.ceil(maxX) - x, Mth.ceil(maxY) - y).transformMaxBounds(pose);
        return scissorArea != null ? scissorArea.intersection(bounds) : bounds;
    }
}
