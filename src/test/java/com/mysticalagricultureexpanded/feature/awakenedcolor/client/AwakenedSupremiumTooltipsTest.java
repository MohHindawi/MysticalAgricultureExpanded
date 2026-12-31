package com.mysticalagricultureexpanded.feature.awakenedcolor.client;

import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AwakenedSupremiumTooltipsTest {
    private static final TextColor ORANGE = TextColor.fromRgb(0xE28400);
    private static final TextColor RED = TextColor.fromLegacyFormat(ChatFormatting.RED);
    private static final IEventBus BUS = BusBuilder.builder().build();

    @BeforeAll
    static void setUp() {
        TestGui.install();
        AwakenedSupremiumTooltips.register(BUS);
    }

    @Test
    void turnsRedValuesOrangeOnAwakenedSupremiumItems() {
        var line = recolored(ModItems.AWAKENED_SUPREMIUM_UPGRADE.get(),
                Component.translatable("tooltip.mysticalagriculture.upgrade_speed", Component.literal("200").withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
                        .withStyle(ChatFormatting.GRAY));

        assertEquals(ORANGE, colorOf(line, "200"));
        assertTrue(styleOf(line, "200").isBold(), "the rest of its style kept");
        assertEquals("Operation Speed: 200x", line.getString(), "same text");
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.GRAY), line.getStyle().getColor());
    }

    @Test
    void turnsRedSiblingsOrange() {
        var line = recolored(ModItems.AWAKENED_SUPREMIUM_INGOT.get(),
                Component.literal("Range: ").append(Component.literal("7").withStyle(ChatFormatting.RED)).append(Component.literal(" blocks")));

        assertEquals(ORANGE, colorOf(line, "7"));
        assertEquals(null, colorOf(line, " blocks"));
        assertEquals("Range: 7 blocks", line.getString());
    }

    @Test
    void turnsRedArgumentsOfArgumentsOrange() {
        var inner = Component.translatable("tooltip.mysticalagricultureexpanded.upgrade.square", Component.literal("15").withStyle(ChatFormatting.RED), 15);
        var line = recolored(ModItems.AWAKENED_SUPREMIUM_UPGRADE.get(), Component.translatable("tooltip.mysticalagricultureexpanded.upgrade.area", inner, inner));

        assertEquals(ORANGE, colorOf(line, "15"));
        var contents = (TranslatableContents) line.getContents();
        assertEquals("tooltip.mysticalagricultureexpanded.upgrade.area", contents.getKey());
    }

    @Test
    void keepsLinesThatAreRedThroughout() {
        var warning = Component.literal("Disabled").withStyle(ChatFormatting.RED);
        assertSame(warning, recolored(ModItems.AWAKENED_SUPREMIUM_UPGRADE.get(), warning));
    }

    @Test
    void keepsTheTierRedSinceItIsStillSupremium() {
        var tier = Component.translatable("tooltip.mysticalagriculture.tier", Component.literal("5").withStyle(ChatFormatting.RED));
        assertSame(tier, recolored(ModItems.AWAKENED_SUPREMIUM_INGOT.get(), tier));
    }

    @Test
    void keepsLinesWithNothingRed() {
        var line = Component.literal("Fuel: ").append(Component.literal("7").withStyle(ChatFormatting.YELLOW));
        assertSame(line, recolored(ModItems.AWAKENED_SUPREMIUM_UPGRADE.get(), line));
    }

    @Test
    void leavesOtherItemsRed() {
        var line = Component.literal("Range: ").append(Component.literal("5").withStyle(ChatFormatting.RED));
        assertSame(line, recolored(ModItems.SUPREMIUM_UPGRADE.get(), line));
        assertEquals(RED, colorOf(line, "5"));
    }

    private static Component recolored(Item item, Component line) {
        var lines = new ArrayList<Component>(List.of(line));
        BUS.post(new ItemTooltipEvent(new ItemStack(item), null, lines, TooltipFlag.NORMAL, Item.TooltipContext.EMPTY));
        return lines.getFirst();
    }

    private static Style styleOf(Component line, String text) {
        return line.visit((style, part) -> part.equals(text) ? Optional.of(style) : Optional.empty(), Style.EMPTY).orElseThrow(() -> new AssertionError(text + " not in " + line.getString()));
    }

    private static @Nullable TextColor colorOf(Component line, String text) {
        return styleOf(line, text).getColor();
    }
}
