package com.mysticalagricultureexpanded.testing;

import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A picture for the docs, drawn as the game draws its GUI, at {@link #SCALE} picture pixels per GUI pixel: fills,
 * texture blits, text in the game's own font with its drop shadow, and tooltips. It can draw what a screen asked
 * {@link TestGui} to draw, so a picture of a screen is laid out by the screen's own code.
 */
public final class DocCanvas {
    /** Picture pixels per GUI pixel: 4, so text drawn at 3/4 size still lands on whole pixels. */
    public static final int SCALE = 4;
    /** The tooltip's background and frame, as the game draws them. */
    private static final int TOOLTIP_BACKGROUND = 0xF0100010;
    private static final int FRAME_TOP = 0x505000FF;
    private static final int FRAME_BOTTOM = 0x5028007F;

    private static final Map<String, BufferedImage> IMAGES = new HashMap<>();
    private static final Glyph[] GLYPHS = glyphs();

    private final BufferedImage image;

    public DocCanvas(int width, int height) {
        this.image = new BufferedImage(width * SCALE, height * SCALE, BufferedImage.TYPE_INT_ARGB);
    }

    public int width() {
        return this.image.getWidth() / SCALE;
    }

    public int height() {
        return this.image.getHeight() / SCALE;
    }

    // --- resources ---------------------------------------------------------------------------------------------------

    /** An image from the classpath, such as {@code assets/minecraft/textures/block/dirt.png}, or null. */
    public static BufferedImage image(String path) {
        return IMAGES.computeIfAbsent(path, key -> {
            try (var stream = TestGui.stream("/" + key)) {
                return stream == null ? null : ImageIO.read(stream);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    /** The texture an identifier like {@code mysticalagriculture:block/stone} names, or null. */
    public static BufferedImage texture(Identifier id) {
        return image("assets/" + id.getNamespace() + "/textures/" + id.getPath() + ".png");
    }

    // --- drawing, in GUI pixels --------------------------------------------------------------------------------------

    /** Fills a rectangle, blending a colour that's partly see-through. */
    public void fill(double x, double y, double w, double h, int argb) {
        int x0 = px(x), y0 = px(y), x1 = px(x + w), y1 = px(y + h);
        for (int j = Math.max(0, y0); j < Math.min(this.image.getHeight(), y1); j++)
            for (int i = Math.max(0, x0); i < Math.min(this.image.getWidth(), x1); i++)
                this.plot(i, j, argb);
    }

    /** Draws part ({@code u, v, uw, vh}, in texture pixels) of a texture into a rectangle, nearest pixel, tinted. */
    public void blit(BufferedImage texture, double u, double v, double uw, double vh, double x, double y, double w, double h, int tint) {
        int x0 = px(x), y0 = px(y), x1 = px(x + w), y1 = px(y + h);
        for (int j = Math.max(0, y0); j < Math.min(this.image.getHeight(), y1); j++)
            for (int i = Math.max(0, x0); i < Math.min(this.image.getWidth(), x1); i++) {
                int tu = (int) Math.floor(u + (i + 0.5 - x0) / (x1 - x0) * uw);
                int tv = (int) Math.floor(v + (j + 0.5 - y0) / (y1 - y0) * vh);
                if (tu < 0 || tv < 0 || tu >= texture.getWidth() || tv >= texture.getHeight())
                    continue;
                this.plot(i, j, ARGB.multiply(texture.getRGB(tu, tv), tint));
            }
    }

    /** Draws a whole texture into a rectangle. */
    public void blit(BufferedImage texture, double x, double y, double w, double h) {
        this.blit(texture, 0, 0, texture.getWidth(), texture.getHeight(), x, y, w, h, -1);
    }

    /** Lays a picture of picture pixels (as from {@link DocModels}) with its top left at a GUI point. */
    public void picture(BufferedImage picture, double x, double y) {
        int x0 = px(x), y0 = px(y);
        for (int j = 0; j < picture.getHeight(); j++)
            for (int i = 0; i < picture.getWidth(); i++)
                if (x0 + i >= 0 && y0 + j >= 0 && x0 + i < this.image.getWidth() && y0 + j < this.image.getHeight())
                    this.plot(x0 + i, y0 + j, picture.getRGB(i, j));
    }

    /** The menu background: dirt at a quarter brightness, 32 GUI pixels to a tile, as behind the game's menus. */
    public void menuBackground() {
        var dirt = image("assets/minecraft/textures/block/dirt.png");
        for (int y = 0; y < this.height(); y += 32)
            for (int x = 0; x < this.width(); x += 32)
                this.blit(dirt, 0, 0, 16, 16, x, y, 32, 32, 0xFF404040);
    }

    // --- text ----------------------------------------------------------------------------------------------------------

    /** The width of the text in GUI pixels, as the game's font measures it. */
    public static int width(FormattedCharSequence text) {
        int[] width = { 0 };
        text.accept((index, style, codepoint) -> {
            width[0] += glyph(codepoint).advance;
            return true;
        });
        return width[0];
    }

    public static int width(Component text) {
        return width(text.getVisualOrderText());
    }

    public static int width(String text) {
        return width(Component.literal(text));
    }

    /** Draws text at a GUI point, in its own colours or {@code color}, with the game's drop shadow if asked. */
    public void text(FormattedCharSequence text, double x, double y, int color, boolean shadow) {
        this.text(text, new Matrix3x2f().translate((float) x, (float) y), 0, 0, color, shadow);
    }

    public void text(Component text, double x, double y, int color, boolean shadow) {
        this.text(text.getVisualOrderText(), x, y, color, shadow);
    }

    public void text(String text, double x, double y, int color, boolean shadow) {
        this.text(Component.literal(text), x, y, color, shadow);
    }

    private void text(FormattedCharSequence text, Matrix3x2fc pose, int x, int y, int color, boolean shadow) {
        if (shadow)
            this.glyphs(text, pose, x + 1, y + 1, color, true);
        this.glyphs(text, pose, x, y, color, false);
    }

    private void glyphs(FormattedCharSequence text, Matrix3x2fc pose, int x, int y, int color, boolean shadow) {
        int[] cursor = { x };
        text.accept((index, style, codepoint) -> {
            var glyph = glyph(codepoint);
            int argb = style.getColor() != null ? 0xFF000000 | style.getColor().getValue() : color;
            if (shadow)
                argb = ARGB.scaleRGB(argb, 0.25F);
            for (int[] pixel : glyph.pixels)
                this.quad(pose, cursor[0] + pixel[0], y + pixel[1], argb);
            cursor[0] += glyph.advance;
            return true;
        });
    }

    /** Fills the GUI pixel {@code (x, y)} as moved by the pose. */
    private void quad(Matrix3x2fc pose, float x, float y, int argb) {
        var a = pose.transformPosition(new Vector2f(x, y));
        var b = pose.transformPosition(new Vector2f(x + 1, y + 1));
        int x0 = Math.round(a.x * SCALE), y0 = Math.round(a.y * SCALE), x1 = Math.round(b.x * SCALE), y1 = Math.round(b.y * SCALE);
        for (int j = Math.max(0, y0); j < Math.min(this.image.getHeight(), y1); j++)
            for (int i = Math.max(0, x0); i < Math.min(this.image.getWidth(), x1); i++)
                this.plot(i, j, argb);
    }

    // --- tooltips ------------------------------------------------------------------------------------------------------

    /** The size in GUI pixels of a tooltip's lines: the widest, and 10 a line plus 2 under the first. */
    public static int[] tooltipSize(List<Component> lines) {
        int width = lines.stream().mapToInt(DocCanvas::width).max().orElse(0) - 1;
        int height = lines.size() * 10 - 2 + (lines.size() > 1 ? 2 : 0);
        return new int[] { width, height };
    }

    /** A tooltip as the game draws it, its lines starting at {@code (x, y)}, the frame around them. */
    public void tooltip(List<Component> lines, double x, double y) {
        var size = tooltipSize(lines);
        int w = size[0], h = size[1];
        this.frame(x, y, w, h);
        double lineY = y;
        for (int i = 0; i < lines.size(); i++) {
            this.text(lines.get(i), x, lineY, 0xFFFFFFFF, true);
            lineY += i == 0 ? 12 : 10;
        }
    }

    /**
     * A tooltip panel like those behind the README's other pictures, its content {@code w} by {@code h} under a white
     * title and a grey line (none if {@code subtitle} is null), on the menu background. Returns the canvas and where the content starts.
     */
    public static Panel panel(String title, @Nullable String subtitle, int w, int h) {
        int margin = 8, frame = 4, pad = 3, head = subtitle == null ? 13 : 24;
        int inner = Math.max(w, Math.max(width(title), subtitle == null ? 0 : width(subtitle)));
        var canvas = new DocCanvas(inner + 2 * (margin + frame + pad), h + head + 2 * (margin + frame + pad));
        canvas.menuBackground();
        int x = margin + frame, y = margin + frame;
        var size = new int[] { inner + 2 * pad, h + head + 2 * pad };
        canvas.frame(x, y, size[0], size[1]);
        canvas.text(title, x + pad, y + pad, 0xFFFFFFFF, true);
        if (subtitle != null)
            canvas.text(subtitle, x + pad, y + pad + 11, 0xFFAAAAAA, true);
        return new Panel(canvas, x + pad + (inner - w) / 2, y + pad + head);
    }

    /** A canvas and the top left of the content in it, in GUI pixels. */
    public record Panel(DocCanvas canvas, int x, int y) { }

    /**
     * The side a card of a before and after picture shows, as the README's other pictures have them: Mystical
     * Agriculture's tinted and framed red, this mod's green, its head and captions in that colour.
     */
    public enum Side {
        BEFORE(0xFFFF5555, 0x38FF3030, 0xC0FF5555), AFTER(0xFF55FF55, 0x3830FF30, 0xC055FF55);

        public final int color;
        private final int tint, frame;

        Side(int color, int tint, int frame) {
            this.color = color;
            this.tint = tint;
            this.frame = frame;
        }
    }

    /** One card of a before and after picture: its head at the top and its captions, one a line, at the bottom. */
    public record Card(Side side, String head, List<String> captions) {
        public Card(Side side, String head, String... captions) {
            this(side, head, List.of(captions));
        }
    }

    /** Space between the two cards, above a card's content for its head, and a caption line. */
    private static final int CARD_GAP = 6, CARD_HEAD = 20, CAPTION = 10;

    /** A before and after picture, and the top left of each card's content in it, in GUI pixels. */
    public record Comparison(DocCanvas canvas, int[] x, int y) {
        public int x(int side) {
            return this.x[side];
        }
    }

    /**
     * A panel with two cards side by side, before and after, laid out as the README's other pictures are: each card
     * fits its head and captions, and a {@code w} by {@code h} content centred under its head, and the two share the
     * panel's width.
     */
    public static Comparison comparison(String title, @Nullable String subtitle, Card before, Card after, int w, int h) {
        var cards = List.of(before, after);
        int cardW = w + 16, captions = 0;
        for (var card : cards) {
            cardW = Math.max(cardW, width(card.head()) + 16);
            for (var caption : card.captions())
                cardW = Math.max(cardW, width(caption) + 16);
            captions = Math.max(captions, card.captions().size());
        }
        int inner = Math.max(2 * cardW + CARD_GAP, Math.max(width(title), subtitle == null ? 0 : width(subtitle)));
        cardW = (inner - CARD_GAP) / 2;
        int cardH = CARD_HEAD + h + (captions == 0 ? 8 : 10 + CAPTION * captions);
        var panel = panel(title, subtitle, 2 * cardW + CARD_GAP, cardH);
        var canvas = panel.canvas();
        int top = panel.y();
        var x = new int[2];
        for (int i = 0; i < 2; i++) {
            int left = panel.x() + i * (cardW + CARD_GAP);
            canvas.card(cards.get(i), left, top, cardW, cardH);
            x[i] = left + (cardW - w) / 2;
        }
        return new Comparison(canvas, x, top + CARD_HEAD);
    }

    private void card(Card card, int x, int y, int w, int h) {
        var side = card.side();
        this.fill(x, y, w, h, side.tint);
        this.fill(x, y, w, 1, side.frame);
        this.fill(x, y + h - 1, w, 1, side.frame);
        this.fill(x, y + 1, 1, h - 2, side.frame);
        this.fill(x + w - 1, y + 1, 1, h - 2, side.frame);
        double centre = x + w / 2.0;
        this.text(card.head(), Math.floor(centre - width(card.head()) / 2.0), y + 6, side.color, true);
        int captionY = y + h - 4 - CAPTION * card.captions().size();
        for (var caption : card.captions()) {
            this.text(caption, Math.floor(centre - width(caption) / 2.0), captionY, side.color, true);
            captionY += CAPTION;
        }
    }

    /** A tooltip's frame and background around a {@code w} by {@code h} area. */
    private void frame(double x, double y, int w, int h) {
        this.fill(x - 3, y - 4, w + 6, 1, TOOLTIP_BACKGROUND);
        this.fill(x - 3, y + h + 3, w + 6, 1, TOOLTIP_BACKGROUND);
        this.fill(x - 3, y - 3, w + 6, h + 6, TOOLTIP_BACKGROUND);
        this.fill(x - 4, y - 3, 1, h + 6, TOOLTIP_BACKGROUND);
        this.fill(x + w + 3, y - 3, 1, h + 6, TOOLTIP_BACKGROUND);
        this.fill(x - 3, y - 3, w + 6, 1, FRAME_TOP);
        this.fill(x - 3, y + h + 2, w + 6, 1, FRAME_BOTTOM);
        for (int i = 0; i < h + 4; i++) {
            int c = ARGB.srgbLerp(i / (float) (h + 3), FRAME_TOP, FRAME_BOTTOM);
            this.fill(x - 3, y - 2 + i, 1, 1, c);
            this.fill(x + w + 2, y - 2 + i, 1, 1, c);
        }
    }

    // --- what a screen drew --------------------------------------------------------------------------------------------

    /**
     * Draws what was drawn into {@link TestGui}, moved by {@code (x, y)}: fills, blits of plain textures and text, in
     * order. Items and 3D pictures are left to the caller, who knows what they look like.
     */
    public void drawn(TestGui.Drawn drawn, int x, int y) {
        for (var element : drawn.elements()) {
            if (element instanceof ColoredRectangleRenderState fill) {
                var a = fill.pose().transformPosition(new Vector2f(fill.x0(), fill.y0()));
                var b = fill.pose().transformPosition(new Vector2f(fill.x1(), fill.y1()));
                this.fill(x + Math.min(a.x, b.x), y + Math.min(a.y, b.y), Math.abs(b.x - a.x), Math.abs(b.y - a.y), fill.col1());
            } else if (element instanceof BlitRenderState blit) {
                var id = TestGui.Drawn.texture(blit);
                var texture = image("assets/" + id.getNamespace() + "/" + id.getPath());
                if (texture == null)
                    continue;
                var a = blit.pose().transformPosition(new Vector2f(blit.x0(), blit.y0()));
                var b = blit.pose().transformPosition(new Vector2f(blit.x1(), blit.y1()));
                int tw = texture.getWidth(), th = texture.getHeight();
                this.blit(texture, blit.u0() * tw, blit.v0() * th, (blit.u1() - blit.u0()) * tw, (blit.v1() - blit.v0()) * th,
                        x + a.x, y + a.y, b.x - a.x, b.y - a.y, blit.color());
            }
        }
        for (var text : drawn.texts())
            this.text(text, x, y);
    }

    private void text(GuiTextRenderState text, int x, int y) {
        var pose = new Matrix3x2f().translate(x, y).mul(text.pose);
        this.text(text.text, pose, text.x, text.y, text.color, text.dropShadow);
    }

    // --- output --------------------------------------------------------------------------------------------------------

    public void save(File file) {
        try {
            file.getParentFile().mkdirs();
            ImageIO.write(this.image, "png", file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public BufferedImage image() {
        return this.image;
    }

    private static int px(double gui) {
        return (int) Math.round(gui * SCALE);
    }

    private void plot(int x, int y, int argb) {
        int alpha = ARGB.alpha(argb);
        if (alpha == 0)
            return;
        if (alpha == 255) {
            this.image.setRGB(x, y, argb);
            return;
        }
        int under = this.image.getRGB(x, y);
        float a = alpha / 255F, ua = ARGB.alpha(under) / 255F;
        float out = a + ua * (1 - a);
        int r = Math.round((ARGB.red(argb) * a + ARGB.red(under) * ua * (1 - a)) / out);
        int g = Math.round((ARGB.green(argb) * a + ARGB.green(under) * ua * (1 - a)) / out);
        int b = Math.round((ARGB.blue(argb) * a + ARGB.blue(under) * ua * (1 - a)) / out);
        this.image.setRGB(x, y, ARGB.color(Math.round(out * 255), r, g, b));
    }

    // --- the font ------------------------------------------------------------------------------------------------------

    /** A glyph of the game's ascii.png: its opaque pixels and its advance, its width plus a pixel (4 for a space). */
    private record Glyph(List<int[]> pixels, int advance) { }

    private static Glyph glyph(int codepoint) {
        return codepoint >= 0 && codepoint < GLYPHS.length && GLYPHS[codepoint] != null ? GLYPHS[codepoint] : GLYPHS['?'];
    }

    private static Glyph[] glyphs() {
        var sheet = image("assets/minecraft/textures/font/ascii.png");
        int cell = sheet.getWidth() / 16;
        var glyphs = new Glyph[256];
        for (int code = 32; code < 127; code++) {
            var pixels = new java.util.ArrayList<int[]>();
            int right = -1;
            for (int y = 0; y < cell; y++)
                for (int x = 0; x < cell; x++)
                    if (ARGB.alpha(sheet.getRGB((code % 16) * cell + x, (code / 16) * cell + y)) > 0) {
                        pixels.add(new int[] { x, y });
                        right = Math.max(right, x);
                    }
            glyphs[code] = new Glyph(pixels, code == ' ' ? 4 : right + 2);
        }
        return glyphs;
    }
}
