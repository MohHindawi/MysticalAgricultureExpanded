package com.mysticalagricultureexpanded.client;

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
import com.mysticalagricultureexpanded.compat.automation.client.AutomationScreenLayouts;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestClient;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.BeforeAll;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    @BeforeAll
    static void setUp() {
        TestClient.install();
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

    /**
     * The screen as built, its menu with the slots moved, a menu of the same kind as its
     * mod builds it, and its texture.
     */
    private record Built(BaseContainerScreen<?> screen, AbstractContainerMenu menu, AbstractContainerMenu original, BufferedImage texture) {
        static Built of(Class<? extends BaseContainerScreen<?>> screenClass) throws IOException {
            var constructor = screenClass.getConstructors()[0];
            @SuppressWarnings("unchecked")
            var menuClass = (Class<? extends AbstractContainerMenu>) constructor.getParameterTypes()[0];
            var menu = TestClient.menu(menuClass);
            var screen = (BaseContainerScreen<?>) TestClient.newInstance(constructor, menu, TestClient.inventory(), Component.empty());
            var texture = readTexture(screenClass, field(screen, "bgTexture", Identifier.class));
            var built = new Built(screen, menu, TestClient.menu(menuClass), texture);

            // What the screen mixins do as the screen is built, which unit tests run without: they run on a server
            built.layout().arrange(menu);
            if (screen instanceof InfuserScreen)
                AutomationScreenLayouts.hideInsaniumSlot(menu);
            return built;
        }

        MachineScreenLayout layout() {
            var layout = MachineScreenLayout.of(this.screen);
            assertNotNull(layout);
            return layout;
        }

        /** The background as the rearranged screen draws it: its texture down to the new height, then the layout's. */
        BufferedImage draw() {
            var layout = this.layout();
            var picture = new BufferedImage(layout.width(), layout.shortHeight(), BufferedImage.TYPE_INT_ARGB);
            copy(this.texture, picture, 0, 0, layout.width(), layout.shortHeight(), 0, 0);

            var half = layout.machineHalf();
            for (int x = half.x(); x < half.x() + half.width(); x++)
                for (int y = half.y(); y < half.y() + half.height(); y++)
                    picture.setRGB(x, y, MachineScreenLayout.BACKGROUND_COLOR);

            for (var c : layout.copies())
                copy(this.texture, picture, c.from().x(), c.from().y(), c.from().width(), c.from().height(), c.toX(), c.toY());
            return picture;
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
