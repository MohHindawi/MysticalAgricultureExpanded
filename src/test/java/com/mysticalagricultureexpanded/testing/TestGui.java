package com.mysticalagricultureexpanded.testing;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.opengl.GlTextureView;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.text2speech.Narrator;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationThunk;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.joml.Matrix4fc;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.data.AtlasIds;
import net.minecraft.locale.Language;
import net.minecraft.util.Util;
import net.minecraft.util.thread.BlockableEventLoop;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringDecomposer;
import org.jspecify.annotations.Nullable;
import sun.misc.Unsafe;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.lang.reflect.Constructor;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Draws widgets in a unit test, without a window or a GPU. Since 26.1 the game draws in two steps: widgets fill a
 * {@link GuiRenderState} with what to draw, and the renderer draws that later. This runs the first step with a
 * {@code Minecraft} that has just enough for it: textures and sprites that are never uploaded (each one has its own so
 * a test can tell what was drawn with what), vanilla's font with the real width of each character, and the English
 * text of the game and the mods. What a widget draws can then be checked like any other value.
 */
public final class TestGui {
    private static final Unsafe UNSAFE = TestClient.unsafe();
    private static final String[] LANG_NAMESPACES = { "minecraft", "neoforge", "cucumber", "mysticalagriculture", "mysticalautomation",
            "mysticalagricultureexpanded" };

    /** Each texture's view, to tell which texture something was drawn with. */
    private static final Map<GpuTextureView, Identifier> TEXTURES = new HashMap<>();
    /** Each GUI sprite, by the {@code u0} it was given, which nothing else uses here. */
    private static final List<Identifier> SPRITES = new ArrayList<>();
    /** The textures of the atlases, whose blits are told apart by their sprite. */
    private static final Set<Identifier> ATLASES = new HashSet<>();

    /** What the game was asked to run on its thread, through {@code Minecraft.schedule}, until {@link #runScheduled}. */
    private static final Queue<Runnable> SCHEDULED = new ConcurrentLinkedQueue<>();
    private static boolean installed;

    private TestGui() { }

    /** Sets up the {@code Minecraft} of {@link TestClient} for drawing. */
    public static synchronized void install() {
        TestClient.install();
        TestItems.bind();
        if (installed)
            return;

        var minecraft = Minecraft.getInstance();
        TestClient.setField(Minecraft.class, minecraft, "font", font());
        TestClient.setField(Minecraft.class, minecraft, "textureManager", textureManager());
        TestClient.setField(Minecraft.class, minecraft, "atlasManager", atlasManager());
        TestClient.setField(Minecraft.class, minecraft, "window", window());
        TestClient.setField(Minecraft.class, minecraft, "itemModelResolver", itemModelResolver());
        TestClient.setField(BlockableEventLoop.class, minecraft, "pendingRunnables", SCHEDULED);
        var sounds = TestClient.allocate(SoundManager.class);
        TestClient.setField(SoundManager.class, sounds, "soundEngine", TestClient.allocate(SoundEngine.class));
        TestClient.setField(Minecraft.class, minecraft, "soundManager", sounds);
        TestClient.setField(Minecraft.class, minecraft, "lastInputType", InputType.MOUSE);
        var narrator = TestClient.allocate(GameNarrator.class);
        TestClient.setField(GameNarrator.class, narrator, "narrator", Narrator.EMPTY);
        TestClient.setField(Minecraft.class, minecraft, "narrator", narrator);
        Language.inject(language());
        installed = true;
    }

    /** Runs what the game was asked to run on its next tick, as it would. */
    public static void runScheduled() {
        Runnable task;
        while ((task = SCHEDULED.poll()) != null)
            task.run();
    }

    /** Forgets what the game was asked to run. */
    public static void clearScheduled() {
        SCHEDULED.clear();
    }

    /** What the widget draws with the mouse at this point. */
    public static Drawn draw(AbstractWidget widget, int mouseX, int mouseY) {
        var state = new GuiRenderState();
        var gfx = new GuiGraphicsExtractor(Minecraft.getInstance(), state, mouseX, mouseY);
        widget.extractRenderState(gfx, mouseX, mouseY, 0);
        return new Drawn(state, gfx);
    }

    /** What {@code extract} draws, with the mouse nowhere near it. */
    public static Drawn draw(Consumer<GuiGraphicsExtractor> extract) {
        var state = new GuiRenderState();
        var gfx = new GuiGraphicsExtractor(Minecraft.getInstance(), state, -1, -1);
        extract.accept(gfx);
        return new Drawn(state, gfx);
    }

    /**
     * What the widget draws once the mouse has rested on this point: a widget's own tooltip only shows on a frame after
     * the one the mouse came in on.
     */
    public static Drawn drawResting(AbstractWidget widget, int mouseX, int mouseY) {
        draw(widget, mouseX, mouseY);
        long start = Util.getMillis();
        while (Util.getMillis() <= start)
            Thread.onSpinWait();
        return draw(widget, mouseX, mouseY);
    }

    /** Clicks the middle of the widget with this mouse button (0 left, 1 right, 2 middle); whether it took the click. */
    public static boolean click(AbstractWidget widget, int button) {
        var event = new MouseButtonEvent(widget.getX() + widget.getWidth() / 2.0, widget.getY() + widget.getHeight() / 2.0, new MouseButtonInfo(button, 0));
        return widget.mouseClicked(event, false);
    }

    /** What the widget tells a screen reader, by kind; parts of one kind are joined with a space. */
    public static Map<NarratedElementType, String> narration(AbstractWidget widget) {
        var narration = new EnumMap<NarratedElementType, String>(NarratedElementType.class);
        widget.updateNarration(new NarrationElementOutput() {
            @Override
            public void add(NarratedElementType type, NarrationThunk<?> contents) {
                contents.getText(text -> narration.merge(type, text, (a, b) -> a + " " + b));
            }

            @Override
            public NarrationElementOutput nest() {
                return this;
            }
        });
        return narration;
    }

    /** What was drawn, in the order it was drawn. */
    public record Drawn(GuiRenderState state, GuiGraphicsExtractor gfx) {
        public List<GuiElementRenderState> elements() {
            var elements = new ArrayList<GuiElementRenderState>();
            this.state.forEachElement(elements::add, GuiRenderState.TraverseRange.ALL);
            return elements;
        }

        public List<ColoredRectangleRenderState> fills() {
            return this.elements().stream().filter(ColoredRectangleRenderState.class::isInstance).map(ColoredRectangleRenderState.class::cast).toList();
        }

        public List<BlitRenderState> blits() {
            return this.elements().stream().filter(BlitRenderState.class::isInstance).map(BlitRenderState.class::cast).toList();
        }

        public List<GuiTextRenderState> texts() {
            var texts = new ArrayList<GuiTextRenderState>();
            this.state.forEachText(texts::add);
            return texts;
        }

        public List<PictureInPictureRenderState> pictures() {
            var pictures = new ArrayList<PictureInPictureRenderState>();
            this.state.forEachPictureInPicture(pictures::add);
            return pictures;
        }

        public List<GuiItemRenderState> items() {
            var items = new ArrayList<GuiItemRenderState>();
            this.state.forEachItem(items::add);
            return items;
        }

        /** The item drawn. */
        public static Item item(GuiItemRenderState item) {
            return (Item) ((List<?>) item.itemStackRenderState().getModelIdentity()).getFirst();
        }

        /** The texture a blit drew from: a texture's own name, or a sprite's. */
        public static Identifier texture(BlitRenderState blit) {
            var texture = TEXTURES.get(blit.textureSetup().texure0());
            if (texture == null || ATLASES.contains(texture))
                return SPRITES.get((int) blit.u0());
            return texture;
        }

        /** The text as a string. */
        public static String string(GuiTextRenderState text) {
            var builder = new StringBuilder();
            text.text.accept((index, style, codepoint) -> {
                builder.appendCodePoint(codepoint);
                return true;
            });
            return builder.toString();
        }

        /** The tooltip the widget asked for this frame, line by line, or nothing. Draws it, so only once. */
        public List<String> tooltip() {
            int before = this.texts().size();
            this.gfx.extractDeferredElements(0, 0, 0);
            return this.texts().stream().skip(before).map(Drawn::string).toList();
        }

        /**
         * Everything drawn that isn't wholly inside the area, fills, blits and text alike, as text for a failure
         * message: nothing for a widget that keeps to itself. The tooltip isn't counted until {@link #tooltip} draws it.
         */
        public List<String> outside(ScreenRectangle area) {
            var outside = new ArrayList<String>();
            for (var element : this.elements())
                if (element.bounds() != null && !area.encompasses(element.bounds()))
                    outside.add(element.getClass().getSimpleName() + " " + element.bounds());
            for (var item : this.items())
                if (item.bounds() != null && !area.encompasses(item.bounds()))
                    outside.add(item(item) + " " + item.bounds());
            for (var text : this.texts())
                if (text.bounds() != null && !area.encompasses(text.bounds()))
                    outside.add("\"" + string(text) + "\" " + text.bounds());
            return outside;
        }

        /** The text drawn, as strings. */
        public List<String> strings() {
            return this.texts().stream().map(Drawn::string).toList();
        }
    }

    /** Vanilla's font as far as widths go: the ASCII bitmap's glyph widths and a 4-wide space. */
    private static Font font() {
        var advances = new HashMap<Integer, Float>();
        advances.put((int) ' ', 4f);
        var json = json("/assets/minecraft/font/include/default.json");
        for (var element : json.getAsJsonArray("providers")) {
            var provider = element.getAsJsonObject();
            if (!"minecraft:font/ascii.png".equals(provider.get("file").getAsString()))
                continue;

            try (var stream = resource("/assets/minecraft/textures/font/ascii.png")) {
                var image = ImageIO.read(stream);
                var rows = provider.getAsJsonArray("chars");
                int cellHeight = image.getHeight() / rows.size();
                for (int row = 0; row < rows.size(); row++) {
                    var chars = rows.get(row).getAsString().codePoints().toArray();
                    int cellWidth = image.getWidth() / chars.length;
                    for (int column = 0; column < chars.length; column++) {
                        if (chars[column] == 0 || chars[column] == ' ')
                            continue;
                        int width = 0;
                        for (int x = cellWidth - 1; x >= 0 && width == 0; x--) {
                            for (int y = 0; y < cellHeight; y++) {
                                if ((image.getRGB(column * cellWidth + x, row * cellHeight + y) >>> 24) != 0) {
                                    width = x + 1;
                                    break;
                                }
                            }
                        }
                        advances.put(chars[column], (float) width + 1);
                    }
                }
            } catch (IOException e) {
                throw new IllegalStateException("Can't read the font", e);
            }
        }

        GlyphSource source = new GlyphSource() {
            @Override
            public BakedGlyph getGlyph(int codepoint) {
                float advance = advances.getOrDefault(codepoint, 6f);
                GlyphInfo info = () -> advance;
                return new BakedGlyph() {
                    @Override
                    public GlyphInfo info() {
                        return info;
                    }

                    @Override
                    public TextRenderable.@Nullable Styled createGlyph(float x, float y, int color,
                            int shadowColor, Style style, float boldOffset, float shadowOffset) {
                        // Drawn glyphs give the text its bounds: a bitmap glyph is 8 high and a pixel narrower than its advance
                        return codepoint == ' ' ? null : new Glyph(x, y, x + advance - 1, y + 8, style);
                    }
                };
            }

            @Override
            public BakedGlyph getRandomGlyph(RandomSource random, int width) {
                return this.getGlyph('?');
            }
        };
        return new Font(new Font.Provider() {
            @Override
            public GlyphSource glyphs(FontDescription font) {
                return source;
            }

            @Override
            public EffectGlyph effect() {
                return (x0, y0, x1, y1, depth, color, shadowColor, shadowOffset) -> null;
            }
        });
    }

    /** A window the size of a 1080p screen at GUI scale 4. */
    /** Draws an item as the item itself, so a test can tell which was drawn ({@link Drawn#item}). */
    private static ItemModelResolver itemModelResolver() {
        return new ItemModelResolver(null) {
            @Override
            public void appendItemLayers(ItemStackRenderState output, ItemStack item, ItemDisplayContext displayContext,
                    @Nullable Level level, @Nullable ItemOwner owner, int seed) {
                output.appendModelIdentityElement(item.getItem());
            }
        };
    }

    private static Window window() {
        var window = TestClient.allocate(Window.class);
        TestClient.setInt(Window.class, window, "guiScaledWidth", 480);
        TestClient.setInt(Window.class, window, "guiScaledHeight", 270);
        return window;
    }

    /** A glyph that only has a place. */
    private record Glyph(float left, float top, float right, float bottom, Style style) implements TextRenderable.Styled {
        @Override
        public void render(Matrix4fc pose, VertexConsumer buffer, int packedLightCoords, boolean flat) { }

        @Override
        @Deprecated
        public RenderType renderType(Font.DisplayMode displayMode) {
            throw new UnsupportedOperationException();
        }

        @Override
        public GpuTextureView textureView() {
            throw new UnsupportedOperationException();
        }

        @Override
        public RenderPipeline guiPipeline() {
            throw new UnsupportedOperationException();
        }
    }

    /** Textures that are never loaded, each with a view of its own. */
    private static TextureManager textureManager() {
        var manager = TestClient.allocate(TextureManager.class);
        var byPath = new HashMap<Identifier, AbstractTexture>() {
            @Override
            public AbstractTexture get(Object key) {
                return this.computeIfAbsent((Identifier) key, TestGui::texture);
            }
        };
        TestClient.setField(TextureManager.class, manager, "byPath", byPath);
        return manager;
    }

    private static AbstractTexture texture(Identifier id) {
        var texture = TestClient.allocate(SimpleTexture.class);
        var view = TestClient.allocate(GlTextureView.class);
        TestClient.setField(AbstractTexture.class, texture, "textureView", view);
        TEXTURES.put(view, id);
        return texture;
    }

    /** Every atlas asked for, each with every sprite asked for, and each sprite with a {@code u0} of its own. */
    private static AtlasManager atlasManager() {
        Constructor<?> entry;
        try {
            entry = Class.forName("net.minecraft.client.resources.model.sprite.AtlasManager$AtlasEntry").getDeclaredConstructors()[0];
            entry.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Can't fake the atlases", e);
        }
        var atlases = new HashMap<Identifier, Object>() {
            @Override
            public Object get(Object key) {
                return this.computeIfAbsent((Identifier) key, id -> TestClient.newInstance(entry, atlas(id), null));
            }
        };
        var manager = TestClient.allocate(AtlasManager.class);
        TestClient.setField(AtlasManager.class, manager, "atlasById", atlases);
        return manager;
    }

    private static TextureAtlas atlas(Identifier id) {
        var atlas = TestClient.allocate(TextureAtlas.class);
        var location = id.withPath("textures/atlas/" + id.getPath() + ".png");
        ATLASES.add(location);
        TestClient.setField(TextureAtlas.class, atlas, "location", location);
        var sprites = new HashMap<Identifier, TextureAtlasSprite>() {
            @Override
            public TextureAtlasSprite getOrDefault(Object key, TextureAtlasSprite fallback) {
                return this.computeIfAbsent((Identifier) key, sprite -> sprite(location, sprite));
            }
        };
        TestClient.setField(TextureAtlas.class, atlas, "texturesByName", sprites);
        TestClient.setField(TextureAtlas.class, atlas, "missingSprite", sprites.getOrDefault(MissingTextureAtlasSprite.getLocation(), null));
        return atlas;
    }

    private static TextureAtlasSprite sprite(Identifier atlas, Identifier id) {
        var contents = TestClient.allocate(SpriteContents.class);
        TestClient.setField(SpriteContents.class, contents, "name", id);
        TestClient.setInt(SpriteContents.class, contents, "width", 16);
        TestClient.setInt(SpriteContents.class, contents, "height", 16);
        TestClient.setField(SpriteContents.class, contents, "additionalMetadata", List.of());

        var sprite = TestClient.allocate(TextureAtlasSprite.class);
        TestClient.setField(TextureAtlasSprite.class, sprite, "atlasLocation", atlas);
        TestClient.setField(TextureAtlasSprite.class, sprite, "contents", contents);
        TestClient.setFloat(TextureAtlasSprite.class, sprite, "u0", SPRITES.size());
        TestClient.setFloat(TextureAtlasSprite.class, sprite, "u1", SPRITES.size() + 1);
        TestClient.setFloat(TextureAtlasSprite.class, sprite, "v1", 1);
        SPRITES.add(id);
        return sprite;
    }

    /** The English text of the game and the mods. */
    private static Language language() {
        var strings = new HashMap<String, String>();
        for (var namespace : LANG_NAMESPACES) {
            try (var stream = stream("/assets/" + namespace + "/lang/en_us.json")) {
                if (stream != null)
                    Language.loadFromJson(stream, strings::put);
            } catch (IOException e) {
                throw new IllegalStateException("Can't read the " + namespace + " text", e);
            }
        }

        return new Language() {
            @Override
            public String getOrDefault(String key, String fallback) {
                return strings.getOrDefault(key, fallback);
            }

            @Override
            public boolean has(String key) {
                return strings.containsKey(key);
            }

            @Override
            public boolean isDefaultRightToLeft() {
                return false;
            }

            @Override
            public FormattedCharSequence getVisualOrder(FormattedText text) {
                return output -> text.visit((style, contents) -> StringDecomposer.iterateFormatted(contents, style, output)
                        ? Optional.empty() : FormattedText.STOP_ITERATION, Style.EMPTY).isPresent();
            }

            @Override
            public Map<String, String> getLanguageData() {
                return strings;
            }
        };
    }

    private static JsonObject json(String path) {
        try (var stream = resource(path)) {
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException("Can't read " + path, e);
        }
    }

    /** A resource from any module: Minecraft's own are in Minecraft's. */
    public static @Nullable InputStream stream(String path) {
        for (var loader : new ClassLoader[] { Minecraft.class.getClassLoader(), Thread.currentThread().getContextClassLoader(), TestGui.class.getClassLoader() }) {
            var stream = loader.getResourceAsStream(path.substring(1));
            if (stream != null)
                return stream;
        }
        return Minecraft.class.getResourceAsStream(path);
    }

    private static InputStream resource(String path) {
        var stream = stream(path);
        if (stream == null)
            throw new IllegalStateException(path + " isn't on the classpath");
        return stream;
    }
}
