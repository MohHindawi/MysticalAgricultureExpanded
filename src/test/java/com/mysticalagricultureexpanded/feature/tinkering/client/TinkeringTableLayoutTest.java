package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.blakebr0.cucumber.iface.IToggleableSlot;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Tinkering Table's new layout: where its slots go, and its screen drawn as MA draws it, from its texture, with
 * the layout's redrawing in between. Each picture is saved to {@code build/test-screens}.
 */
class TinkeringTableLayoutTest {
    private static final int BACKGROUND = 0xFFC6C6C6;
    private static final int WIDTH = 176;
    private static final int HEIGHT = 197;
    /** Where MA's texture has the plain slot it draws over the padlocked frame of an open slot. */
    private static final int PLAIN_SLOT_U = 8;
    private static final int PLAIN_SLOT_V = 115;
    private static final int ITEM_SLOT = 0;
    private static final List<Integer> AUGMENT_SLOTS = List.of(1, 2);
    private static final List<Integer> ESSENCE_SLOTS = List.of(3, 4, 5, 6);
    private static final int FIRST_INVENTORY_SLOT = 7;
    /** Where MA puts "Inventory" and, with the machines' screens rearranged, the title. */
    private static final int INVENTORY_LABEL_Y = 103;
    private static final int TITLE_Y = 8;

    private static BufferedImage texture;

    @BeforeAll
    static void setUp() throws IOException {
        TestGui.install();
        TestItems.bind();
        var path = "assets/" + TinkeringTableLayout.TEXTURE.getNamespace() + "/" + TinkeringTableLayout.TEXTURE.getPath();
        try (var stream = TinkeringTableLayout.class.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(stream, "no texture " + path);
            texture = ImageIO.read(stream);
        }
    }

    @Test
    void theItemGoesLeftTheAugmentsSideBySideAndTheEssencesInARowUnderThem() {
        var menu = arranged(null);

        assertEquals(List.of(12, 49), position(menu, ITEM_SLOT));
        assertEquals(List.of(List.of(42, 37), List.of(60, 37)), AUGMENT_SLOTS.stream().map(i -> position(menu, i)).toList());
        assertEquals(List.of(List.of(42, 71), List.of(60, 71), List.of(78, 71), List.of(96, 71)),
                ESSENCE_SLOTS.stream().map(i -> position(menu, i)).toList());
    }

    @Test
    void theInventoryStaysWhereItIs() {
        var before = TestClient.menu(TinkeringTableContainer.class);
        var after = arranged(null);

        for (int i = FIRST_INVENTORY_SLOT; i < before.slots.size(); i++)
            assertEquals(position(before, i), position(after, i), "inventory slot " + i);
    }

    @Test
    void nothingMovesWithTheOptionOrTheChangesOff() {
        for (var option : List.of(ModConfigs.TINKERING_TABLE_REARRANGE_SCREEN, ModConfigs.TINKERING_TABLE_CHANGES_ENABLED)) {
            TestConfig.with(option, false, () -> {
                var before = TestClient.menu(TinkeringTableContainer.class);
                var after = TestClient.menu(TinkeringTableContainer.class);
                TinkeringTableLayout.arrange(after);
                for (int i = 0; i < before.slots.size(); i++)
                    assertEquals(position(before, i), position(after, i), "slot " + i);

                assertEquals(List.of(), TestGui.draw(gfx -> TinkeringTableLayout.extractBackground(gfx, 0, 0, after.slots)).blits());
                assertEquals(List.of(), TestGui.draw(gfx -> TinkeringTableLayout.extractLabels(gfx, font())).texts());
            });
        }
    }

    @Test
    void anEmptyTableShowsItsBoxAndEverySlotPadlocked() {
        var menu = arranged(null);
        var picture = picture(menu, "tinkering_table_empty");

        assertBox(picture, menu);
        assertPadlocked(picture, menu, union(AUGMENT_SLOTS, ESSENCE_SLOTS));
        assertNothingElse(picture, menu);
    }

    @Test
    void aSwordOpensItsAugmentSlot() {
        var menu = arranged(ModItems.INFERIUM_SWORD::get);
        var picture = picture(menu, "tinkering_table_one_augment");

        assertOpen(picture, menu, List.of(1));
        assertPadlocked(picture, menu, union(List.of(2), ESSENCE_SLOTS));
        assertNothingElse(picture, menu);
    }

    @Test
    void anAwakenedSupremiumSwordOpensBothAugmentSlots() {
        var menu = arranged(ModItems.AWAKENED_SUPREMIUM_SWORD::get);
        var picture = picture(menu, "tinkering_table_two_augments");

        assertOpen(picture, menu, AUGMENT_SLOTS);
        assertPadlocked(picture, menu, ESSENCE_SLOTS);
        assertNothingElse(picture, menu);
    }

    @Test
    void aStaffOpensTheEssenceSlotsAndItsAugmentSlot() {
        var menu = arranged(ModItems.INFERIUM_STAFF::get);
        var picture = picture(menu, "tinkering_table_staff");

        assertOpen(picture, menu, union(List.of(1), ESSENCE_SLOTS));
        assertPadlocked(picture, menu, List.of(2));
        assertNothingElse(picture, menu);
    }

    @Test
    void takingTheItemOutPadlocksItsSlotsAgain() {
        var menu = arranged(ModItems.INFERIUM_STAFF::get);
        menu.getSlot(ITEM_SLOT).set(ItemStack.EMPTY);
        var picture = picture(menu, "tinkering_table_emptied");

        assertPadlocked(picture, menu, union(AUGMENT_SLOTS, ESSENCE_SLOTS));
    }

    @Test
    void theBlankStripOfTheTextureIsBlank() {
        assertTrue(isBlank(texture, TinkeringTableLayout.BLANK_U, TinkeringTableLayout.BLANK_V, TinkeringTableLayout.AREA_WIDTH, TinkeringTableLayout.BLANK_HEIGHT));
    }

    @Test
    void theRedrawingIsWhereTheScreenIs() {
        var menu = arranged(null);
        var blits = TestGui.draw(gfx -> TinkeringTableLayout.extractBackground(gfx, 100, 50, menu.slots)).blits();
        var slot = menu.getSlot(2);

        assertTrue(blits.stream().allMatch(blit -> TestGui.Drawn.texture(blit).equals(TinkeringTableLayout.TEXTURE)));
        assertTrue(blits.stream().anyMatch(blit -> blit.x0() == 100 + slot.x - 1 && blit.y0() == 50 + slot.y - 1
                && blit.x1() - blit.x0() == 18 && blit.y1() - blit.y0() == 18), "the second augment slot's frame");
    }

    @Test
    void eachRowIsHeadedOverItsFirstSlot() {
        var menu = arranged(null);
        var texts = headings();

        assertEquals(List.of("Augments", "Essences (WIP)"), texts.stream().map(TestGui.Drawn::string).toList());
        assertEquals(List.of(menu.getSlot(1).x, menu.getSlot(1).y - TinkeringTableLayout.HEADING_UP), List.of(texts.get(0).x, texts.get(0).y));
        assertEquals(List.of(menu.getSlot(3).x, menu.getSlot(3).y - TinkeringTableLayout.HEADING_UP), List.of(texts.get(1).x, texts.get(1).y));
        assertTrue(texts.stream().allMatch(text -> text.color == TinkeringTableLayout.COLOR));
    }

    @Test
    void headingsAndSlotsStayClearOfEachOtherTheTitleAndTheInventory() {
        var menu = arranged(null);
        var boxes = new ArrayList<ScreenRectangle>();
        boxes.add(new ScreenRectangle((WIDTH - width("Tinkering Table")) / 2, TITLE_Y, width("Tinkering Table"), font().lineHeight - 1));
        boxes.add(new ScreenRectangle(8, INVENTORY_LABEL_Y, width("Inventory"), font().lineHeight - 1));
        for (var text : headings())
            boxes.add(new ScreenRectangle(text.x, text.y, width(TestGui.Drawn.string(text)), font().lineHeight - 1));
        var item = menu.getSlot(ITEM_SLOT);
        boxes.add(new ScreenRectangle(item.x - TinkeringTableLayout.BOX_INSET, item.y - TinkeringTableLayout.BOX_INSET, TinkeringTableLayout.BOX, TinkeringTableLayout.BOX));
        for (int i : union(AUGMENT_SLOTS, ESSENCE_SLOTS))
            boxes.add(frame(menu, i));

        var area = new ScreenRectangle(TinkeringTableLayout.AREA_X, TinkeringTableLayout.AREA_Y, TinkeringTableLayout.AREA_WIDTH, TinkeringTableLayout.AREA_HEIGHT);
        for (var box : boxes.subList(2, boxes.size()))
            assertTrue(contains(area, box), box + " outside the redrawn area");
        for (int i = 0; i < boxes.size(); i++)
            for (int j = i + 1; j < boxes.size(); j++)
                assertNull(boxes.get(i).intersection(boxes.get(j)), boxes.get(i) + " overlaps " + boxes.get(j));
    }

    private static TinkeringTableContainer arranged(@Nullable Supplier<Item> item) {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        TinkeringTableLayout.arrange(menu);
        if (item != null)
            menu.getSlot(ITEM_SLOT).set(new ItemStack(item.get()));
        return menu;
    }

    private static List<GuiTextRenderState> headings() {
        return TestGui.draw(gfx -> TinkeringTableLayout.extractLabels(gfx, font())).texts();
    }

    private static List<Integer> position(TinkeringTableContainer menu, int index) {
        var slot = menu.getSlot(index);
        return List.of(slot.x, slot.y);
    }

    private static ScreenRectangle frame(TinkeringTableContainer menu, int index) {
        var slot = menu.getSlot(index);
        return new ScreenRectangle(slot.x - 1, slot.y - 1, TinkeringTableLayout.FRAME, TinkeringTableLayout.FRAME);
    }

    private static List<Integer> union(List<Integer> a, List<Integer> b) {
        var all = new ArrayList<>(a);
        all.addAll(b);
        return all;
    }

    /** The screen's background as MA draws it, with the layout's redrawing after its texture and before its plain slots. */
    private static BufferedImage picture(TinkeringTableContainer menu, String name) {
        var picture = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
        copy(0, 0, WIDTH, HEIGHT, picture, 0, 0);
        for (var blit : TestGui.draw(gfx -> TinkeringTableLayout.extractBackground(gfx, 0, 0, menu.slots)).blits()) {
            int width = blit.x1() - blit.x0(), height = blit.y1() - blit.y0();
            assertEquals(width, Math.round((blit.u1() - blit.u0()) * 256), "a blit stretched across");
            assertEquals(height, Math.round((blit.v1() - blit.v0()) * 256), "a blit stretched down");
            copy(Math.round(blit.u0() * 256), Math.round(blit.v0() * 256), width, height, picture, blit.x0(), blit.y0());
        }
        for (var slot : menu.slots)
            if (slot instanceof IToggleableSlot && slot.isActive())
                copy(PLAIN_SLOT_U, PLAIN_SLOT_V, 16, 16, picture, slot.x, slot.y);
        save(picture, name);
        return picture;
    }

    private static void assertBox(BufferedImage picture, TinkeringTableContainer menu) {
        var item = menu.getSlot(ITEM_SLOT);
        int inset = TinkeringTableLayout.BOX_INSET;
        assertTrue(matches(picture, item.x - inset, item.y - inset, TinkeringTableLayout.BOX_U, TinkeringTableLayout.BOX_V, TinkeringTableLayout.BOX), "the item's box");
    }

    /** Open slots have MA's plain slot drawn in their frame. */
    private static void assertOpen(BufferedImage picture, TinkeringTableContainer menu, List<Integer> slots) {
        for (int index : slots) {
            var slot = menu.getSlot(index);
            assertTrue(matches(picture, slot.x, slot.y, PLAIN_SLOT_U, PLAIN_SLOT_V, 16), "slot " + index + " is open");
        }
    }

    /** Padlocked slots show MA's padlocked frame, padlock and all. */
    private static void assertPadlocked(BufferedImage picture, TinkeringTableContainer menu, List<Integer> slots) {
        for (int index : slots) {
            var slot = menu.getSlot(index);
            assertTrue(matches(picture, slot.x - 1, slot.y - 1, TinkeringTableLayout.FRAME_U, TinkeringTableLayout.FRAME_V, TinkeringTableLayout.FRAME),
                    "slot " + index + " is padlocked");
        }
    }

    /** Nothing of MA's old layout, its arrows or its slots where they were, is left between the title and "Inventory". */
    private static void assertNothingElse(BufferedImage picture, TinkeringTableContainer menu) {
        var drawn = new ArrayList<ScreenRectangle>();
        var item = menu.getSlot(ITEM_SLOT);
        drawn.add(new ScreenRectangle(item.x - TinkeringTableLayout.BOX_INSET, item.y - TinkeringTableLayout.BOX_INSET, TinkeringTableLayout.BOX, TinkeringTableLayout.BOX));
        for (int i : union(AUGMENT_SLOTS, ESSENCE_SLOTS))
            drawn.add(frame(menu, i));

        for (int x = TinkeringTableLayout.AREA_X; x < TinkeringTableLayout.AREA_X + TinkeringTableLayout.AREA_WIDTH; x++) {
            for (int y = TinkeringTableLayout.AREA_Y; y < TinkeringTableLayout.AREA_Y + TinkeringTableLayout.AREA_HEIGHT; y++) {
                var pixel = new ScreenRectangle(x, y, 1, 1);
                if (drawn.stream().noneMatch(box -> box.intersection(pixel) != null))
                    assertEquals(BACKGROUND, picture.getRGB(x, y), "a pixel left at " + x + ", " + y);
            }
        }
    }

    private static boolean matches(BufferedImage picture, int x0, int y0, int u, int v, int size) {
        for (int x = 0; x < size; x++)
            for (int y = 0; y < size; y++)
                if (picture.getRGB(x0 + x, y0 + y) != texture.getRGB(u + x, v + y))
                    return false;
        return true;
    }

    private static boolean isBlank(BufferedImage picture, int x0, int y0, int width, int height) {
        for (int x = x0; x < x0 + width; x++)
            for (int y = y0; y < y0 + height; y++)
                if (picture.getRGB(x, y) != BACKGROUND)
                    return false;
        return true;
    }

    private static boolean contains(ScreenRectangle outer, ScreenRectangle inner) {
        return inner.left() >= outer.left() && inner.top() >= outer.top() && inner.right() <= outer.right() && inner.bottom() <= outer.bottom();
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

    private static int width(String text) {
        return font().width(text);
    }

    private static net.minecraft.client.gui.Font font() {
        return Minecraft.getInstance().font;
    }
}
