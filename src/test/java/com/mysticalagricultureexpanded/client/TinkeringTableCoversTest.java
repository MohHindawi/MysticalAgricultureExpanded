package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.iface.IToggleableSlot;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the Tinkering Table screen shows of its slots: drawn as MA draws it, from its texture, with the covers on top.
 * Each picture is saved to {@code build/test-screens}.
 */
class TinkeringTableCoversTest {
    private static final int BACKGROUND = 0xFFC6C6C6;
    private static final int WIDTH = 176;
    private static final int HEIGHT = 197;
    /** Where MA's texture has the plain slot it draws over the padlocked frame of an open slot. */
    private static final int PLAIN_SLOT_U = 8;
    private static final int PLAIN_SLOT_V = 115;
    private static final int ITEM_SLOT = 0;
    private static final int FIRST_AUGMENT_SLOT = 1;
    private static final int SECOND_AUGMENT_SLOT = 2;
    private static final List<Integer> ESSENCE_SLOTS = List.of(3, 4, 5, 6);
    /** A slot's frame, around the 16 by 16 item, from one pixel above and left of it. */
    private static final int FRAME = 18;

    private static BufferedImage texture;

    @BeforeAll
    static void setUp() throws IOException {
        TestGui.install();
        TestItems.bind();
        var path = "assets/" + TinkeringTableCovers.TEXTURE.getNamespace() + "/" + TinkeringTableCovers.TEXTURE.getPath();
        try (var stream = TinkeringTableCovers.class.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(stream, "no texture " + path);
            texture = ImageIO.read(stream);
        }
    }

    @Test
    void theBlankPartOfTheTextureCoversEitherArrow() {
        int width = Math.max(TinkeringTableCovers.LEFT_ARROW.width(), TinkeringTableCovers.RIGHT_ARROW.width());
        int height = Math.max(TinkeringTableCovers.LEFT_ARROW.height(), TinkeringTableCovers.RIGHT_ARROW.height());

        assertTrue(isBlank(texture, TinkeringTableCovers.BLANK_U, TinkeringTableCovers.BLANK_V, width, height));
    }

    @Test
    void anEmptyTableShowsEverySlotPadlocked() {
        var picture = picture(null, "tinkering_table_empty");

        assertPadlocked(picture, List.of(FIRST_AUGMENT_SLOT, SECOND_AUGMENT_SLOT, 3, 4, 5, 6));
        assertNoArrows(picture);
        assertFalse(isBlank(picture, 75, 44, 26, 26), "the item slot");
    }

    @Test
    void anItemWithOneAugmentSlotLeavesTheOthersPadlocked() {
        var picture = picture(ModItems.INFERIUM_SWORD::get, "tinkering_table_one_augment");

        assertOpen(picture, List.of(FIRST_AUGMENT_SLOT));
        assertPadlocked(picture, List.of(SECOND_AUGMENT_SLOT, 3, 4, 5, 6));
        assertNoArrows(picture);
    }

    @Test
    void anItemWithTwoAugmentSlotsOpensBoth() {
        var picture = picture(ModItems.AWAKENED_SUPREMIUM_SWORD::get, "tinkering_table_two_augments");

        assertOpen(picture, List.of(FIRST_AUGMENT_SLOT, SECOND_AUGMENT_SLOT));
        assertPadlocked(picture, ESSENCE_SLOTS);
        assertNoArrows(picture);
    }

    @Test
    void aStaffOpensTheEssenceSlotsAndItsAugmentSlot() {
        var picture = picture(ModItems.INFERIUM_STAFF::get, "tinkering_table_staff");

        assertOpen(picture, List.of(FIRST_AUGMENT_SLOT, 3, 4, 5, 6));
        assertPadlocked(picture, List.of(SECOND_AUGMENT_SLOT));
        assertNoArrows(picture);
    }

    @Test
    void onlyTheArrowsAreCoveredWhateverIsInTheTable() {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        var arrows = List.of(TinkeringTableCovers.LEFT_ARROW, TinkeringTableCovers.RIGHT_ARROW);
        assertEquals(arrows, TinkeringTableCovers.covered(), "empty");

        menu.getSlot(ITEM_SLOT).set(new ItemStack(ModItems.INFERIUM_STAFF.get()));

        assertEquals(arrows, TinkeringTableCovers.covered(), "a staff");
        assertEquals(2, covers().size());
    }

    @Test
    void withoutLabelsBothArrowsStay() {
        TestConfig.with(ModConfigs.TINKERING_TABLE_LABEL_SLOTS, false, () -> {
            var sword = picture(ModItems.INFERIUM_SWORD::get, "tinkering_table_one_augment_unlabelled");
            assertFalse(isBlank(sword, TinkeringTableCovers.LEFT_ARROW), "the left arrow");
            assertFalse(isBlank(sword, TinkeringTableCovers.RIGHT_ARROW), "the right arrow");
            assertEquals(List.of(), covers());
        });
    }

    @Test
    void coversNothingWithTheChangesOff() {
        TestConfig.with(ModConfigs.TINKERING_TABLE_CHANGES_ENABLED, false, () -> assertEquals(List.of(), covers()));
    }

    @Test
    void coversAreDrawnWhereTheScreenIs() {
        var blits = TestGui.draw(gfx -> TinkeringTableCovers.extract(gfx, 100, 50)).blits();
        var arrow = TinkeringTableCovers.RIGHT_ARROW;

        assertTrue(blits.stream().allMatch(blit -> TestGui.Drawn.texture(blit).equals(TinkeringTableCovers.TEXTURE)));
        assertTrue(blits.stream().anyMatch(blit -> blit.x0() == 100 + arrow.x() && blit.y0() == 50 + arrow.y()
                && blit.x1() - blit.x0() == arrow.width() && blit.y1() - blit.y0() == arrow.height()), "the right arrow");
    }

    private static List<BlitRenderState> covers() {
        return TestGui.draw(gfx -> TinkeringTableCovers.extract(gfx, 0, 0)).blits();
    }

    /** The screen's background with this item in the table, drawn as MA draws it and then the covers. */
    private static BufferedImage picture(Supplier<Item> item, String name) {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        if (item != null)
            menu.getSlot(ITEM_SLOT).set(new ItemStack(item.get()));

        var picture = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        copy(0, 0, WIDTH, HEIGHT, picture, 0, 0);
        for (var slot : menu.slots)
            if (slot instanceof IToggleableSlot && slot.isActive())
                copy(PLAIN_SLOT_U, PLAIN_SLOT_V, 16, 16, picture, slot.x, slot.y);
        for (var blit : TestGui.draw(gfx -> TinkeringTableCovers.extract(gfx, 0, 0)).blits()) {
            int width = blit.x1() - blit.x0(), height = blit.y1() - blit.y0();
            assertEquals(width, Math.round((blit.u1() - blit.u0()) * 256), "a blit stretched across");
            assertEquals(height, Math.round((blit.v1() - blit.v0()) * 256), "a blit stretched down");
            copy(Math.round(blit.u0() * 256), Math.round(blit.v0() * 256), width, height, picture, blit.x0(), blit.y0());
        }
        save(picture, name);
        return picture;
    }

    private static void assertNoArrows(BufferedImage picture) {
        assertTrue(isBlank(picture, TinkeringTableCovers.LEFT_ARROW), "no left arrow");
        assertTrue(isBlank(picture, TinkeringTableCovers.RIGHT_ARROW), "no right arrow");
    }

    /** Open slots have MA's plain slot drawn over their padlocked frame. */
    private static void assertOpen(BufferedImage picture, List<Integer> slots) {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        for (int index : slots) {
            Slot slot = menu.getSlot(index);
            assertTrue(matches(picture, slot.x, slot.y, PLAIN_SLOT_U, PLAIN_SLOT_V), "slot " + index + " is open");
        }
    }

    /** Padlocked slots are left as MA's texture draws them, padlock and all. */
    private static void assertPadlocked(BufferedImage picture, List<Integer> slots) {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        for (int index : slots) {
            Slot slot = menu.getSlot(index);
            assertTrue(matches(picture, slot.x - 1, slot.y - 1, slot.x - 1, slot.y - 1, FRAME), "slot " + index + " is as in MA");
            assertFalse(matches(picture, slot.x, slot.y, PLAIN_SLOT_U, PLAIN_SLOT_V), "slot " + index + " has its padlock");
        }
    }

    /** Whether the 16 by 16 square of the picture at (x, y) is the texture's at (u, v). */
    private static boolean matches(BufferedImage picture, int x, int y, int u, int v) {
        return matches(picture, x, y, u, v, 16);
    }

    private static boolean matches(BufferedImage picture, int x0, int y0, int u, int v, int size) {
        for (int x = 0; x < size; x++)
            for (int y = 0; y < size; y++)
                if (picture.getRGB(x0 + x, y0 + y) != texture.getRGB(u + x, v + y))
                    return false;
        return true;
    }

    private static void assertFalse(boolean condition, String message) {
        org.junit.jupiter.api.Assertions.assertFalse(condition, message);
    }

    private static boolean isBlank(BufferedImage picture, TinkeringTableCovers.Area area) {
        return isBlank(picture, area.x(), area.y(), area.width(), area.height());
    }

    private static boolean isBlank(BufferedImage picture, int x0, int y0, int width, int height) {
        for (int x = x0; x < x0 + width; x++)
            for (int y = y0; y < y0 + height; y++)
                if (picture.getRGB(x, y) != BACKGROUND)
                    return false;
        return true;
    }

    private static void copy(int fromX, int fromY, int width, int height, BufferedImage to, int toX, int toY) {
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                to.setRGB(toX + x, toY + y, texture.getRGB(fromX + x, fromY + y));
    }

    private static void save(BufferedImage picture, String name) {
        try {
            var folder = new File("build/test-screens");
            folder.mkdirs();
            ImageIO.write(picture, "png", new File(folder, name + ".png"));
        } catch (IOException e) {
            throw new IllegalStateException("Can't save " + name, e);
        }
    }
}
