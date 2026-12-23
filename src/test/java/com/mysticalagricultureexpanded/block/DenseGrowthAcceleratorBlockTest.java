package com.mysticalagricultureexpanded.block;

import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.config.ModFeatureFlags;
import com.mysticalagricultureexpanded.init.ModBlocks;
import com.mysticalagricultureexpanded.lib.DenseAcceleratorTier;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DenseGrowthAcceleratorBlockTest {
    @BeforeAll
    static void bindItems() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void tooltipGivesTheSpeedRangeAndOverride() {
        var tooltip = tooltip(DenseAcceleratorTier.TERTIUM);

        assertEquals(List.of("Grows the plant above it 9x as fast as a Growth Accelerator.", "Range: 3 Blocks",
                "Normal Growth Accelerators stop affecting plants this boosts."), text(tooltip));
        assertEquals(ChatFormatting.GRAY.getColor(), color(tooltip.get(0)));
        assertEquals(ChatFormatting.GRAY.getColor(), color(tooltip.get(1)));
        assertEquals(ChatFormatting.DARK_GRAY.getColor(), color(tooltip.get(2)));
        assertEquals(DenseAcceleratorTier.TERTIUM.getTextColor().getColor(), color(arg(tooltip.get(0))), "speed in the tier's color");
        assertEquals(DenseAcceleratorTier.TERTIUM.getTextColor().getColor(), color(arg(tooltip.get(1))), "range in the tier's color");
    }

    @ParameterizedTest
    @EnumSource(DenseAcceleratorTier.class)
    void tooltipGivesEachTiersRangeFromTheConfig(DenseAcceleratorTier tier) {
        assertEquals("Range: " + tier.getDefaultRange() + " Blocks", text(tooltip(tier)).get(1));
    }

    @Test
    void tooltipGivesTheSpeedFromTheConfig() {
        TestConfig.with(ModConfigs.DENSE_ACCELERATOR_RANDOM_TICKS, 4, () ->
                assertEquals("Grows the plant above it 4x as fast as a Growth Accelerator.", text(tooltip(DenseAcceleratorTier.INFERIUM)).getFirst()));
    }

    @Test
    void tooltipLeavesOutTheOverrideWhenItIsOff() {
        TestConfig.with(ModConfigs.DENSE_ACCELERATOR_OVERRIDES_NORMAL, false, () ->
                assertEquals(2, tooltip(DenseAcceleratorTier.INFERIUM).size()));
    }

    @Test
    void tooltipSaysWhenItIsDisabled() {
        TestConfig.with(ModConfigs.DENSE_ACCELERATORS_ENABLED, false, () -> {
            var tooltip = tooltip(DenseAcceleratorTier.INFERIUM);
            assertEquals(List.of("Disabled in the config."), text(tooltip));
            assertEquals(ChatFormatting.RED.getColor(), color(tooltip.getFirst()));
        });
    }

    @Test
    void isGatedByItsTiersFeatureFlag() {
        for (var tier : DenseAcceleratorTier.values())
            assertEquals(ModFeatureFlags.denseAccelerator(tier), block(tier).getFeatureFlag());
    }

    private static DenseGrowthAcceleratorBlock block(DenseAcceleratorTier tier) {
        return (DenseGrowthAcceleratorBlock) ModBlocks.DENSE_GROWTH_ACCELERATORS.get(tier).get();
    }

    private static List<Component> tooltip(DenseAcceleratorTier tier) {
        var lines = new ArrayList<Component>();
        var block = block(tier);
        block.appendHoverText(new ItemStack(block), Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT, lines::add, TooltipFlag.NORMAL);
        return lines;
    }

    private static List<String> text(List<Component> tooltip) {
        return tooltip.stream().map(Component::getString).toList();
    }

    private static Integer color(Component line) {
        var color = line.getStyle().getColor();
        return color == null ? null : color.getValue();
    }

    private static Component arg(Component line) {
        return (Component) ((TranslatableContents) line.getContents()).getArgs()[0];
    }
}
