package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.cucumber.client.screen.BaseContainerScreen;
import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.HarvesterScreen;
import com.blakebr0.mysticalagriculture.client.screen.OreInfuserScreen;
import com.blakebr0.mysticalagriculture.client.screen.ReprocessorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SoulExtractorScreen;
import com.blakebr0.mysticalagriculture.client.screen.SouliumSpawnerScreen;
import com.blakebr0.mysticalautomation.client.screen.AwakeningAltarnatorScreen;
import com.blakebr0.mysticalautomation.client.screen.CrafterScreen;
import com.blakebr0.mysticalautomation.client.screen.EnchanternatorScreen;
import com.blakebr0.mysticalautomation.client.screen.FarmerScreen;
import com.blakebr0.mysticalautomation.client.screen.FertilizerScreen;
import com.blakebr0.mysticalautomation.client.screen.InfuserScreen;
import com.blakebr0.mysticalautomation.client.screen.InfusionAltarnatorScreen;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.client.AutomationScreenLayouts;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Builds every machine screen {@link MachineScreenLayout} rearranges, as the game does (moving its slots as the screen mixins do),
 * draws its background the way the layout does onto the screen's own texture, and checks that every slot the player
 * can see sits in a slot frame of that picture: a slot moved without its frame, or a frame moved without its slot,
 * shows up here. Also checks the screen itself: the slots stay inside it, don't overlap, and the upgrade slot stays
 * where its mod has it. Each picture is saved to {@code build/test-screens} with the slots outlined, to look at when
 * a check fails.
 */
class MachineScreenLayoutTest {
    private static final int DARK = 0xFF373737;
    private static final int LIGHT = 0xFFFFFFFF;
    /** How far a frame's edge may be from the item in it: 1 for a slot, 5 for a big output box. */
    private static final int FRAME_REACH = 5;
    private static final int ITEM = 16;
    private static final File PICTURES = new File("build/test-screens");
    private static final Identifier FUEL_PLACEHOLDER = MysticalAgricultureExpanded.resource("textures/gui/fuel_slot_placeholder.png");

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    static Stream<Class<? extends BaseContainerScreen<?>>> screens() {
        return Stream.of(
                EssenceFurnaceScreen.class, ReprocessorScreen.class, SoulExtractorScreen.class,
                SouliumSpawnerScreen.class, OreInfuserScreen.class, HarvesterScreen.class,
                FarmerScreen.class, FertilizerScreen.class, CrafterScreen.class, InfuserScreen.class,
                EnchanternatorScreen.class, InfusionAltarnatorScreen.class, AwakeningAltarnatorScreen.class);
    }

    @ParameterizedTest
    @MethodSource("screens")
    void everyScreenHasALayout(Class<? extends BaseContainerScreen<?>> screenClass) {
        assertTrue(ModConfigs.machinesRearrangeScreens(), "screens are rearranged by default");
        assertNotNull(MachineScreenLayout.ofClass(screenClass));
    }

    @ParameterizedTest
    @MethodSource("screens")
    void slotsSitInTheirFrames(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
        var built = Built.of(screenClass);
        var picture = built.draw();
        save(picture, built.menu, screenClass.getSimpleName());

        var problems = new ArrayList<String>();
        var visible = new ArrayList<Slot>();
        for (int i = 0; i < built.menu.slots.size(); i++) {
            var slot = built.menu.slots.get(i);
            if (!isShown(slot, picture))
                continue;
            visible.add(slot);
            frameProblem(picture, slot).ifPresent(problem -> problems.add(describe(built.menu, slot) + ": " + problem));
        }

        var upgrade = built.original.slots.getFirst();
        var arrangedUpgrade = built.menu.slots.getFirst();
        if (upgrade.x != arrangedUpgrade.x || upgrade.y != arrangedUpgrade.y)
            problems.add("the upgrade slot moved from (%d, %d) to (%d, %d)".formatted(upgrade.x, upgrade.y, arrangedUpgrade.x, arrangedUpgrade.y));

        for (int i = 0; i < visible.size(); i++) {
            for (int j = i + 1; j < visible.size(); j++) {
                var a = visible.get(i);
                var b = visible.get(j);
                if (Math.abs(a.x - b.x) < ITEM + 2 && Math.abs(a.y - b.y) < ITEM + 2)
                    problems.add(describe(built.menu, a) + " overlaps " + describe(built.menu, b));
            }
        }

        // Every slot that shows without the layout shows with it, but for the Insanium slot the Infuser can hide
        var originalPicture = built.originalPicture();
        for (int i = 0; i < built.menu.slots.size(); i++) {
            boolean hidden = !isShown(built.menu.slots.get(i), picture);
            boolean hiddenBefore = !isShown(built.original.slots.get(i), originalPicture);
            boolean hiddenOnPurpose = built.screen instanceof InfuserScreen && i == AutomationScreenLayouts.INSANIUM_SLOT
                    && AutomationScreenLayouts.hidesInsaniumSlot();
            if (hidden && !hiddenBefore && !hiddenOnPurpose)
                problems.add(describe(built.menu, built.menu.slots.get(i)) + " is out of sight");
            if (hiddenOnPurpose && !hidden)
                problems.add("the Insanium slot shows");
        }

        if (!problems.isEmpty())
            fail(screenClass.getSimpleName() + ":\n  " + String.join("\n  ", problems));
    }

    /** The checks themselves, on the screens as their mods draw them. */
    @ParameterizedTest
    @MethodSource("screens")
    void slotsSitInTheirFramesWithoutTheLayout(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
        var built = Built.of(screenClass);
        var picture = built.originalPicture();
        var problems = new ArrayList<String>();
        for (var slot : built.original.slots) {
            if (isShown(slot, picture))
                frameProblem(picture, slot).ifPresent(problem -> problems.add(describe(built.original, slot) + ": " + problem));
        }
        assertEquals(List.of(), problems);
    }

    @ParameterizedTest
    @MethodSource("screens")
    void emptyFuelSlotShowsTheCoalOutlineInTheMiddle(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
        var built = Built.of(screenClass);
        var fuel = built.fuelSlot();
        var elements = built.extractBackground(true).elements();

        // Last, so the fuel slot's frame copied back doesn't cover it
        var outline = assertInstanceOf(BlitRenderState.class, elements.getLast());
        assertEquals(FUEL_PLACEHOLDER, TestGui.Drawn.texture(outline));
        assertEquals(List.of(0, 0, 16, 16), List.of(outline.x0(), outline.y0(), outline.x1(), outline.y1()));
        assertEquals(List.of(0F, 1F, 0F, 1F), List.of(outline.u0(), outline.u1(), outline.v0(), outline.v1()), "the whole outline");
        assertEquals(fuel.x - 0.5F, outline.pose().m20(), "half a pixel left of the item, at an even GUI scale");
        assertEquals(fuel.y - 0.5F, outline.pose().m21(), "half a pixel above the item");
        assertEquals(1, built.extractBackground(true).blits().stream().filter(blit -> TestGui.Drawn.texture(blit).equals(FUEL_PLACEHOLDER)).count());
    }

    @ParameterizedTest
    @MethodSource("screens")
    void paintsOverTheWholeMachineHalfFirst(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
        var built = Built.of(screenClass);
        var half = built.layout().machineHalf();
        var fills = built.extractBackground(false).fills();

        assertEquals(1, fills.size());
        var fill = fills.getFirst();
        assertEquals(fill, built.extractBackground(false).elements().getFirst());
        assertEquals(List.of(MachineScreenLayout.BORDER, MachineScreenLayout.BORDER, built.layout().width() - MachineScreenLayout.BORDER,
                MachineScreenLayout.LOWER_TOP - built.layout().rise()), List.of(left(fill), top(fill), right(fill), bottom(fill)),
                "inside the border, down to where the lower half now starts");
        assertEquals(List.of(half.x(), half.y(), half.x() + half.width(), half.y() + half.height()), List.of(left(fill), top(fill), right(fill), bottom(fill)));
        assertEquals(MachineScreenLayout.BACKGROUND_COLOR, fill.col1());
        assertEquals(MachineScreenLayout.BACKGROUND_COLOR, fill.col2());
    }

    @ParameterizedTest
    @MethodSource("screens")
    void fuelSlotWithAnItemHasNoCoalOutline(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
        var built = Built.of(screenClass);
        assertTrue(built.extractBackground(false).blits().stream().noneMatch(blit -> TestGui.Drawn.texture(blit).equals(FUEL_PLACEHOLDER)));
    }

    @Test
    void coalOutlineGoesWhereTheItemWouldAtAnOddGuiScale() throws IOException {
        var built = Built.of(EssenceFurnaceScreen.class);
        var window = Minecraft.getInstance().getWindow();
        TestClient.setInt(Window.class, window, "guiScale", 3);
        try {
            var outline = built.extractBackground(true).blits().getLast();
            assertEquals(built.fuelSlot().x, outline.pose().m20());
            assertEquals(built.fuelSlot().y, outline.pose().m21());
        } finally {
            TestClient.setInt(Window.class, window, "guiScale", 0);
        }
    }

    @ParameterizedTest
    @MethodSource("screens")
    void leftColumnLinesUpWithTheFuelSlot(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
        var built = Built.of(screenClass);
        var layout = built.layout();
        var fuel = built.fuelSlot();
        var upgrade = built.menu.slots.getFirst();
        int left = 100, top = 50;

        var bar = layout.energyBar(left, top, () -> 0, () -> 1);
        assertEquals(left + fuel.x + ITEM / 2, bar.getX() + bar.getWidth() / 2, "the energy bar is centred over the fuel slot");
        assertEquals(top + upgrade.y - 1, bar.getY(), "the energy bar starts level with the upgrade slot's frame");
        assertEquals(top + fuel.y - 3, bar.getY() + bar.getHeight(), "the energy bar ends two rows above the fuel slot's frame");

        var tooltip = layout.fuelTooltip(left, top, fuel, () -> 0);
        assertEquals(List.of(left + fuel.x - 1, top + fuel.y - 1, ITEM + 2, ITEM + 2),
                List.of(tooltip.getX(), tooltip.getY(), tooltip.getWidth(), tooltip.getHeight()), "the fuel tooltip covers the slot's frame");

        // Exclusive bounds, one pixel outside the frame
        assertEquals(List.of(fuel.x - 2, fuel.y - 2, fuel.x + ITEM + 1, fuel.y + ITEM + 1), List.of(MachineScreenLayout.FUEL_HOVER_LEFT,
                layout.fuelHoverTop(), MachineScreenLayout.FUEL_HOVER_RIGHT, layout.fuelHoverBottom()));
    }

    @Test
    void thingsInTheWorkAreaMoveWithIt() {
        var layout = MachineScreenLayout.ofClass(EssenceFurnaceScreen.class);
        assertNotNull(layout);
        assertTrue(layout.workOffset() != 0 && layout.rise() != 0, "a layout that moves the work area both ways");

        assertEquals(50 + layout.workOffset(), MachineScreenLayout.workX(EssenceFurnaceScreen.class, 50));
        assertEquals(60 - layout.rise(), MachineScreenLayout.workY(EssenceFurnaceScreen.class, 60));
        assertEquals(50, MachineScreenLayout.workX(Object.class, 50), "not a machine screen");
        assertEquals(60, MachineScreenLayout.workY(Object.class, 60), "not a machine screen");

        var inWork = widget(100 + 80, 50 + 40);
        layout.moveWidget(inWork, 100, 50);
        assertEquals(List.of(100 + 80 + layout.workOffset(), 50 + 40 - layout.rise()), List.of(inWork.getX(), inWork.getY()));

        var below = widget(100 + 80, 50 + MachineScreenLayout.LOWER_TOP);
        layout.moveWidget(below, 100, 50);
        assertEquals(List.of(100 + 80, 50 + MachineScreenLayout.LOWER_TOP - layout.rise()), List.of(below.getX(), below.getY()),
                "below the machine half, only up");
    }

    @Test
    void nothingMovesWithTheOptionOff() throws IOException {
        var screen = Built.of(EssenceFurnaceScreen.class).screen;
        assertEquals(MachineScreenLayout.TITLE_Y, MachineScreenLayout.titleY(screen));
        TestConfig.with(ModConfigs.MACHINE_REARRANGE_SCREENS, false, () -> {
            assertNull(MachineScreenLayout.of(screen));
            assertEquals(6, MachineScreenLayout.titleY(screen), "where MA has it");
            assertEquals(50, MachineScreenLayout.workX(EssenceFurnaceScreen.class, 50));
            assertEquals(60, MachineScreenLayout.workY(EssenceFurnaceScreen.class, 60));
        });
    }

    // A fill keeps its corners the other way round, the bottom right one first
    private static int left(ColoredRectangleRenderState fill) {
        return Math.min(fill.x0(), fill.x1());
    }

    private static int right(ColoredRectangleRenderState fill) {
        return Math.max(fill.x0(), fill.x1());
    }

    private static int top(ColoredRectangleRenderState fill) {
        return Math.min(fill.y0(), fill.y1());
    }

    private static int bottom(ColoredRectangleRenderState fill) {
        return Math.max(fill.y0(), fill.y1());
    }

    private static AbstractWidget widget(int x, int y) {
        return Button.builder(Component.empty(), _ -> { }).bounds(x, y, 20, 20).build();
    }

    /**
     * The screen as built, its menu with the slots moved, a menu of the same kind as its
     * mod builds it, and its texture.
     */
    private record Built(BaseContainerScreen<?> screen, AbstractContainerMenu menu, AbstractContainerMenu original,
                         Identifier textureName, BufferedImage texture, @Nullable Slot fuel) {
        static Built of(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
            var constructor = screenClass.getConstructors()[0];
            @SuppressWarnings("unchecked")
            var menuClass = (Class<? extends AbstractContainerMenu>) constructor.getParameterTypes()[0];
            var menu = TestClient.menu(menuClass);
            var screen = (BaseContainerScreen<?>) TestClient.newInstance(constructor, menu, TestClient.inventory(), Component.empty());
            var textureName = field(screen, "bgTexture", Identifier.class);
            var layout = MachineScreenLayout.of(screen);
            assertNotNull(layout);

            // What the screen mixins do as the screen is built, which unit tests run without: they run on a server
            var fuel = layout.arrange(menu);
            var built = new Built(screen, menu, TestClient.menu(menuClass), textureName, readTexture(screenClass, textureName), fuel);
            if (screen instanceof InfuserScreen)
                AutomationScreenLayouts.hideInsaniumSlot(menu);
            return built;
        }

        MachineScreenLayout layout() {
            var layout = MachineScreenLayout.of(this.screen);
            assertNotNull(layout);
            return layout;
        }

        /**
         * The background as the rearranged screen draws it: its texture down to the new height, then what
         * {@link MachineScreenLayout#extractBackground} draws over it, with a fuel item in (so no coal outline).
         */
        BufferedImage draw() {
            var layout = this.layout();
            var picture = new BufferedImage(layout.width(), layout.shortHeight(), BufferedImage.TYPE_INT_ARGB);
            copy(this.texture, picture, 0, 0, layout.width(), layout.shortHeight(), 0, 0);

            for (var element : this.extractBackground(false).elements()) {
                if (element instanceof ColoredRectangleRenderState fill) {
                    int dx = (int) fill.pose().m20(), dy = (int) fill.pose().m21();
                    for (int x = left(fill); x < right(fill); x++)
                        for (int y = top(fill); y < bottom(fill); y++)
                            picture.setRGB(x + dx, y + dy, fill.col1());
                } else if (element instanceof BlitRenderState blit && TestGui.Drawn.texture(blit).equals(this.textureName)) {
                    int width = blit.x1() - blit.x0(), height = blit.y1() - blit.y0();
                    assertEquals(width, Math.round((blit.u1() - blit.u0()) * 256), "a blit stretched across");
                    assertEquals(height, Math.round((blit.v1() - blit.v0()) * 256), "a blit stretched down");
                    copy(this.texture, picture, Math.round(blit.u0() * 256), Math.round(blit.v0() * 256), width, height,
                            blit.x0() + (int) blit.pose().m20(), blit.y0() + (int) blit.pose().m21());
                } else {
                    fail("drew something but its texture: " + element);
                }
            }
            return picture;
        }

        /** What the layout draws over the screen's texture, the screen at (0, 0). */
        TestGui.Drawn extractBackground(boolean fuelEmpty) {
            return TestGui.draw(gfx -> this.layout().extractBackground(gfx, this.textureName, 0, 0, fuelEmpty));
        }

        Slot fuelSlot() {
            assertNotNull(this.fuel, "no fuel slot");
            return this.fuel;
        }

        /** The background as its mod draws it. */
        BufferedImage originalPicture() {
            var layout = this.layout();
            var picture = new BufferedImage(layout.width(), layout.height(), BufferedImage.TYPE_INT_ARGB);
            copy(this.texture, picture, 0, 0, layout.width(), layout.height(), 0, 0);
            return picture;
        }
    }

    private static boolean isShown(Slot slot, BufferedImage picture) {
        return slot.isActive() && slot.x >= 0 && slot.y >= 0 && slot.x + ITEM <= picture.getWidth() && slot.y + ITEM <= picture.getHeight();
    }

    /** What's wrong with the frame around this slot, if anything. */
    private static java.util.Optional<String> frameProblem(BufferedImage picture, Slot slot) {
        int x = slot.x;
        int y = slot.y;
        // Slots are grey inside, recipe slots blue: any colour but the frame's and the screen's, in all four corners
        int inside = picture.getRGB(x, y);
        if (inside == DARK || inside == LIGHT || inside == MachineScreenLayout.BACKGROUND_COLOR)
            return java.util.Optional.of("no slot background at (%d, %d), found %s".formatted(x, y, hex(inside)));
        int[][] corners = { { x + ITEM - 1, y }, { x, y + ITEM - 1 }, { x + ITEM - 1, y + ITEM - 1 } };
        for (var corner : corners) {
            int color = picture.getRGB(corner[0], corner[1]);
            if (color != inside)
                return java.util.Optional.of("slot background %s at (%d, %d), %s at its top left".formatted(hex(color), corner[0], corner[1], hex(inside)));
        }

        int midX = x + ITEM / 2;
        int midY = y + ITEM / 2;
        if (!finds(picture, inside, DARK, x - 1, midY, -1, 0))
            return java.util.Optional.of("no frame edge left of it");
        if (!finds(picture, inside, DARK, midX, y - 1, 0, -1))
            return java.util.Optional.of("no frame edge above it");
        if (!finds(picture, inside, LIGHT, x + ITEM, midY, 1, 0))
            return java.util.Optional.of("no frame edge right of it");
        if (!finds(picture, inside, LIGHT, midX, y + ITEM, 0, 1))
            return java.util.Optional.of("no frame edge below it");
        return java.util.Optional.empty();
    }

    /** Whether this colour is within {@link #FRAME_REACH} of the point, looking that way, over slot background only. */
    private static boolean finds(BufferedImage picture, int inside, int color, int x, int y, int dx, int dy) {
        for (int i = 0; i < FRAME_REACH; i++, x += dx, y += dy) {
            if (x < 0 || y < 0 || x >= picture.getWidth() || y >= picture.getHeight())
                return false;
            int found = picture.getRGB(x, y);
            if (found == color)
                return true;
            if (found != inside)
                return false;
        }
        return false;
    }

    private static String describe(AbstractContainerMenu menu, Slot slot) {
        return "slot %d at (%d, %d)".formatted(menu.slots.indexOf(slot), slot.x, slot.y);
    }

    private static String hex(int color) {
        return "%06X".formatted(color & 0xFFFFFF);
    }

    private static void copy(BufferedImage from, BufferedImage to, int fromX, int fromY, int width, int height, int toX, int toY) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int sx = fromX + x, sy = fromY + y, tx = toX + x, ty = toY + y;
                if (sx < from.getWidth() && sy < from.getHeight() && tx >= 0 && ty >= 0 && tx < to.getWidth() && ty < to.getHeight())
                    to.setRGB(tx, ty, from.getRGB(sx, sy));
            }
        }
    }

    private static BufferedImage readTexture(Class<?> screenClass, Identifier texture) throws IOException {
        var path = "assets/" + texture.getNamespace() + "/" + texture.getPath();
        try (var stream = screenClass.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(stream, "no texture " + path);
            return ImageIO.read(stream);
        }
    }

    private static void save(BufferedImage picture, AbstractContainerMenu menu, String name) throws IOException {
        var outlined = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_ARGB);
        var g = outlined.createGraphics();
        g.drawImage(picture, 0, 0, null);
        g.setColor(new Color(255, 0, 255, 160));
        for (var slot : menu.slots)
            g.drawRect(slot.x, slot.y, ITEM - 1, ITEM - 1);
        g.dispose();
        PICTURES.mkdirs();
        ImageIO.write(outlined, "png", new File(PICTURES, name + ".png"));
    }

    private static <T> T field(Object owner, String name, Class<T> type) {
        for (var c = owner.getClass(); c != null; c = c.getSuperclass()) {
            try {
                var field = c.getDeclaredField(name);
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                var value = (T) field.get(owner);
                return value;
            } catch (NoSuchFieldException e) {
                // look in the superclass
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalArgumentException(owner.getClass() + " has no " + name);
    }
}
