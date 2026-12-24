package com.mysticalagricultureexpanded.client;

import com.blakebr0.cucumber.iface.IToggleableSlot;
import com.blakebr0.mysticalagriculture.container.TinkeringTableContainer;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The names the Tinkering Table screen gives its side slots, and where they go. */
class TinkeringTableLabelsTest {
    private static final int ITEM_SLOT = 0;
    private static final int FIRST_AUGMENT_SLOT = 1;
    private static final int SECOND_AUGMENT_SLOT = 2;
    private static final int FIRST_ESSENCE_SLOT = 3;
    /** The inside of the screen's top half, inside its border and above the inventory's label. */
    private static final ScreenRectangle INSIDE = new ScreenRectangle(4, 4, 168, 99);
    /** MA's middle box, around the item slot. */
    private static final ScreenRectangle ITEM_BOX = new ScreenRectangle(75, 44, 26, 26);
    private static final int TITLE_Y = 8;
    /** A slot's frame, around the 16 by 16 item, from one pixel above and left of it. */
    private static final int FRAME = 18;
    /** Every name, in the order they're drawn. */
    private static final List<String> ALL = List.of("I", "Augments", "II", "Air", "Earth", "Water", "Fire");

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @Test
    void theAugmentSlotsAreNamedAndHeaded() {
        var menu = menuWith(ModItems.INFERIUM_SWORD::get);
        var texts = labels(menu);

        assertEquals(ALL, names(texts));
        var slot = menu.getSlot(FIRST_AUGMENT_SLOT);
        var numeral = texts.getFirst();
        assertEquals(slot.x - TinkeringTableLabels.NUMERAL_GAP, numeral.x + width("I"), "I ends left of its slot");
        assertEquals(slot.y + TinkeringTableLabels.TEXT_DOWN, numeral.y);
        var heading = texts.get(1);
        assertEquals(slot.x + 8, heading.x + width("Augments") / 2, "Augments centred over the slot");
        assertEquals(slot.y - TinkeringTableLabels.HEADING_UP, heading.y);
    }

    @Test
    void theEssenceSlotsAreNamedRightOfThem() {
        var menu = menuWith(ModItems.INFERIUM_STAFF::get);
        var texts = labels(menu);

        assertEquals(ALL, names(texts));
        for (int i = 0; i < 4; i++) {
            var slot = menu.getSlot(FIRST_ESSENCE_SLOT + i);
            var text = texts.get(3 + i);
            assertEquals(List.of(slot.x + TinkeringTableLabels.ESSENCE_GAP, slot.y + TinkeringTableLabels.TEXT_DOWN), List.of(text.x, text.y));
        }
    }

    @Test
    void aSwordLeavesTheSecondAugmentAndTheEssenceNamesGrey() {
        assertEquals(colors(Set.of("I")), colorsOf(labels(menuWith(ModItems.INFERIUM_SWORD::get))));
    }

    @Test
    void anItemWithTwoAugmentSlotsHasBothNamedDark() {
        assertEquals(colors(Set.of("I", "II")), colorsOf(labels(menuWith(ModItems.AWAKENED_SUPREMIUM_SWORD::get))));
    }

    @Test
    void aStaffHasItsEssenceNamesDark() {
        assertEquals(colors(Set.of("I", "Air", "Earth", "Water", "Fire")), colorsOf(labels(menuWith(ModItems.INFERIUM_STAFF::get))));
    }

    @Test
    void anEmptyTableHasEveryNameGrey() {
        assertEquals(colors(Set.of()), colorsOf(labels(menuWith(null))));
    }

    @Test
    void takingTheItemOutTurnsItsNamesGrey() {
        var menu = menuWith(ModItems.INFERIUM_STAFF::get);
        assertEquals(colors(Set.of("I", "Air", "Earth", "Water", "Fire")), colorsOf(labels(menu)));

        menu.getSlot(ITEM_SLOT).set(ItemStack.EMPTY);

        assertEquals(colors(Set.of()), colorsOf(labels(menu)));
    }

    @Test
    void noNamesWithTheOptionOrTheChangesOff() {
        var menu = menuWith(ModItems.INFERIUM_STAFF::get);

        TestConfig.with(ModConfigs.TINKERING_TABLE_LABEL_SLOTS, false, () -> assertEquals(List.of(), labels(menu)));
        TestConfig.with(ModConfigs.TINKERING_TABLE_CHANGES_ENABLED, false, () -> assertEquals(List.of(), labels(menu)));
    }

    /** Each name's colour: dark for the heading and these open slots, grey for the padlocked rest. */
    private static Map<String, Integer> colors(Set<String> open) {
        return ALL.stream().collect(Collectors.toMap(name -> name,
                name -> name.equals("Augments") || open.contains(name) ? TinkeringTableLabels.COLOR : TinkeringTableLabels.LOCKED_COLOR));
    }

    private static Map<String, Integer> colorsOf(List<GuiTextRenderState> texts) {
        return texts.stream().collect(Collectors.toMap(TestGui.Drawn::string, text -> text.color));
    }

    @Test
    void namesStayInsideTheScreenClearOfSlotsTheTitleAndEachOther() {
        var menu = menuWith(ModItems.INFERIUM_SWORD::get);
        var boxes = new ArrayList<ScreenRectangle>();
        for (var text : labels(menu)) {
            var box = new ScreenRectangle(text.x, text.y, width(TestGui.Drawn.string(text)), font().lineHeight - 1);
            assertTrue(contains(INSIDE, box), TestGui.Drawn.string(text) + " outside the screen: " + box);
            boxes.add(box);
        }

        var taken = new ArrayList<ScreenRectangle>();
        taken.add(ITEM_BOX);
        taken.add(new ScreenRectangle((176 - width("Tinkering Table")) / 2, TITLE_Y, width("Tinkering Table"), font().lineHeight - 1));
        for (var slot : menu.slots)
            if (slot instanceof IToggleableSlot)
                taken.add(new ScreenRectangle(slot.x - 1, slot.y - 1, FRAME, FRAME));

        for (int i = 0; i < boxes.size(); i++) {
            for (var other : taken)
                assertTrue(boxes.get(i).intersection(other) == null, boxes.get(i) + " overlaps " + other);
            for (int j = i + 1; j < boxes.size(); j++)
                assertTrue(boxes.get(i).intersection(boxes.get(j)) == null, boxes.get(i) + " overlaps " + boxes.get(j));
        }
    }

    private static TinkeringTableContainer menuWith(@Nullable Supplier<Item> item) {
        var menu = TestClient.menu(TinkeringTableContainer.class);
        if (item != null)
            menu.getSlot(ITEM_SLOT).set(new ItemStack(item.get()));
        return menu;
    }

    private static List<GuiTextRenderState> labels(TinkeringTableContainer menu) {
        return TestGui.draw(gfx -> TinkeringTableLabels.extract(gfx, font(), menu.slots)).texts();
    }

    private static List<String> names(List<GuiTextRenderState> texts) {
        return texts.stream().map(TestGui.Drawn::string).toList();
    }

    private static boolean contains(ScreenRectangle outer, ScreenRectangle inner) {
        return inner.left() >= outer.left() && inner.top() >= outer.top() && inner.right() <= outer.right() && inner.bottom() <= outer.bottom();
    }

    private static int width(String text) {
        return font().width(text);
    }

    private static net.minecraft.client.gui.Font font() {
        return Minecraft.getInstance().font;
    }
}
