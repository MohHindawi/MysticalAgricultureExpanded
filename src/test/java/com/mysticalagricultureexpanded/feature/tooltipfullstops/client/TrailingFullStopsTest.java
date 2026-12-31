package com.mysticalagricultureexpanded.feature.tooltipfullstops.client;

import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Tooltip lines of Mystical Agriculture's items without the full stop at their end. */
class TrailingFullStopsTest {
    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void theFullStopAtTheEndGoesAndTheStyleStays() {
        var line = TrailingFullStops.strip(ModAugments.STRENGTH_I.getDescriptionDisplayText());
        assertEquals("Grants Strength I", line.getString());
        assertEquals(List.of(TextColor.fromLegacyFormat(ChatFormatting.GRAY)), colours(line));
    }

    @Test
    void eachPartKeepsItsOwnStyle() {
        var line = TrailingFullStops.strip(Component.literal("Area: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal("17x17.").withStyle(ChatFormatting.RED)));
        assertEquals("Area: 17x17", line.getString());
        assertEquals(List.of(TextColor.fromLegacyFormat(ChatFormatting.GRAY), TextColor.fromLegacyFormat(ChatFormatting.RED)), colours(line));
    }

    @Test
    void aFullStopInAPartOfItsOwnGoesWithItsPart() {
        var line = TrailingFullStops.strip(Component.literal("Done").append(Component.literal(".").withStyle(ChatFormatting.RED)));
        assertEquals("Done", line.getString());
        assertEquals(1, line.getSiblings().size());
    }

    @Test
    void linesWithoutAFullStopAtTheEndStayAsTheyAre() {
        for (var text : List.of("Tier: 3", "Grants Luck. Then more", "Loading...", "Range: 3 Blocks", "")) {
            var line = Component.literal(text);
            assertSame(line, TrailingFullStops.strip(line), text);
        }
    }

    @Test
    void theLinesOfTheListedModsItemsLoseIt() {
        var bus = BusBuilder.builder().build();
        TrailingFullStops.register(bus);
        var tooltip = tooltip(bus, ModAugments.STRENGTH_I.getItem());
        assertEquals("Grants Strength I", tooltip.get(2), "the augment's description, in " + tooltip);
        assertEquals(List.of(), tooltip.stream().filter(line -> line.endsWith(".")).toList());
        assertEquals(List.of("A sentence."), lines(bus, Items.STICK, "A sentence."), "a Minecraft item's");
        assertEquals(List.of("A sentence"), lines(bus, ModAugments.STRENGTH_I.getItem(), "A sentence."));
    }

    @Test
    void theModsCanBeChanged() {
        TestConfig.with(ModConfigs.TOOLTIP_FULL_STOPS_MODS, List.of("minecraft"), () -> {
            var bus = BusBuilder.builder().build();
            TrailingFullStops.register(bus);
            assertEquals(List.of("A sentence"), lines(bus, Items.STICK, "A sentence."));
            assertEquals("Grants Strength I.", tooltip(bus, ModAugments.STRENGTH_I.getItem()).get(2));
        });
        TestConfig.with(ModConfigs.TOOLTIP_FULL_STOPS_MODS, List.of(), () -> {
            var bus = BusBuilder.builder().build();
            TrailingFullStops.register(bus);
            assertEquals("Grants Strength I.", tooltip(bus, ModAugments.STRENGTH_I.getItem()).get(2));
        });
    }

    @Test
    void offTheLinesEndAsTheirModWroteThem() {
        TestConfig.with(ModConfigs.TOOLTIP_FULL_STOPS_ENABLED, false, () -> {
            var bus = BusBuilder.builder().build();
            TrailingFullStops.register(bus);
            assertEquals("Grants Strength I.", tooltip(bus, ModAugments.STRENGTH_I.getItem()).get(2));
            assertEquals(List.of("A sentence."), lines(bus, ModAugments.STRENGTH_I.getItem(), "A sentence."));
        });
    }

    private static List<String> tooltip(IEventBus bus, Item item) {
        var stack = new ItemStack(item);
        return post(bus, stack, new ArrayList<>(stack.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL)));
    }

    private static List<String> lines(IEventBus bus, Item item, String... lines) {
        return post(bus, new ItemStack(item), new ArrayList<>(List.of(lines).stream().<Component>map(Component::literal).toList()));
    }

    private static List<String> post(IEventBus bus, ItemStack stack, List<Component> lines) {
        bus.post(new ItemTooltipEvent(stack, null, lines, TooltipFlag.NORMAL, Item.TooltipContext.EMPTY));
        return lines.stream().map(Component::getString).toList();
    }

    /** The colour of each run of the line's text, in order. */
    private static List<TextColor> colours(Component line) {
        var colours = new ArrayList<TextColor>();
        line.visit((Style style, String text) -> {
            if (!text.isEmpty())
                colours.add(style.getColor());
            return Optional.empty();
        }, Style.EMPTY);
        return colours;
    }
}
