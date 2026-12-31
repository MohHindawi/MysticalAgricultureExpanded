package com.mysticalagricultureexpanded.feature.tinkering.client;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.tinkering.Augment;
import com.blakebr0.mysticalagriculture.api.tinkering.AugmentType;
import com.blakebr0.mysticalagriculture.lib.ModAugments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.testing.TestConfig;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/** What an augment's tooltip says about whether more than one of its kind does anything. */
class AugmentStackingTooltipsTest {
    private static final String ARMOR = "Doesn't stack: one across all your armor is enough";
    private static final String TOOL = "Doesn't stack: one per tool is enough";
    private static final String STACKS = "Stacks: each one adds more";

    @BeforeAll
    static void setUp() {
        TestGui.install();
        TestItems.bind();
    }

    @Test
    void armorAugmentsThatDontStackCountOnceAcrossTheWholeArmor() {
        for (var augment : List.of(ModAugments.HEALTH_BOOST_V, ModAugments.ABSORPTION_I, ModAugments.LUCK_III, ModAugments.NIGHT_VISION,
                ModAugments.HASTE_II, ModAugments.FLIGHT, ModAugments.STEP_ASSIST, ModAugments.NO_FALL_DAMAGE, ModAugments.WITHER_RESISTANCE))
            assertEquals(ARMOR, AugmentStackingTooltips.line(augment).getString(), augment.getId().toString());
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.GOLD), AugmentStackingTooltips.line(ModAugments.HEALTH_BOOST_V).getStyle().getColor());
    }

    @Test
    void toolAugmentsThatDontStackCountOncePerTool() {
        for (var augment : List.of(ModAugments.STRENGTH_III, ModAugments.MINING_AOE_IV, ModAugments.TILLING_AOE_I, ModAugments.PATHING_AOE_II))
            assertEquals(TOOL, AugmentStackingTooltips.line(augment).getString(), augment.getId().toString());
    }

    @Test
    void speedAndAttackAoeAddUp() {
        for (var augment : List.of(ModAugments.SPEED_I, ModAugments.SPEED_III, ModAugments.ATTACK_AOE_I, ModAugments.ATTACK_AOE_III))
            assertEquals(STACKS, AugmentStackingTooltips.line(augment).getString(), augment.getId().toString());
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.GREEN), AugmentStackingTooltips.line(ModAugments.SPEED_I).getStyle().getColor());
    }

    @Test
    void everyMysticalAgricultureAugmentSaysOneAndAnotherModsSaysNothing() {
        for (var augment : MysticalAgricultureAPI.getAugmentRegistry().getAugments())
            assertNotNull(AugmentStackingTooltips.line(augment), augment.getId().toString());
        var other = new Augment(Identifier.fromNamespaceAndPath("othermod", "lucky"), 5, EnumSet.of(AugmentType.HELMET), 0, 0) { };
        assertNull(AugmentStackingTooltips.line(other));
    }

    @Test
    void theLineIsAddedToTheAugmentsTooltipOnlyWhileTheOptionIsOn() {
        var bus = BusBuilder.builder().build();
        AugmentStackingTooltips.register(bus);
        var tooltip = tooltip(bus, ModAugments.HEALTH_BOOST_V.getItem());
        assertEquals(ARMOR, tooltip.getLast());
        assertEquals(1, tooltip.stream().filter(ARMOR::equals).count());
        assertEquals(List.of(), tooltip(bus, ModAugments.HEALTH_BOOST_V.getItem()).stream().filter(line -> line.equals(TOOL) || line.equals(STACKS)).toList());
        assertEquals(List.of(), tooltip(bus, com.blakebr0.mysticalagriculture.init.ModItems.INFERIUM_HELMET.get()).stream().filter(ARMOR::equals).toList(), "not on armor itself");

        TestConfig.with(ModConfigs.AUGMENT_STACKING_ENABLED, false, () -> {
            var off = BusBuilder.builder().build();
            AugmentStackingTooltips.register(off);
            assertEquals(List.of(), tooltip(off, ModAugments.HEALTH_BOOST_V.getItem()).stream().filter(ARMOR::equals).toList());
        });
    }

    private static List<String> tooltip(net.neoforged.bus.api.IEventBus bus, Item item) {
        var stack = new ItemStack(item);
        var lines = new ArrayList<>(stack.getTooltipLines(Item.TooltipContext.EMPTY, null, TooltipFlag.NORMAL));
        bus.post(new ItemTooltipEvent(stack, null, lines, TooltipFlag.NORMAL, Item.TooltipContext.EMPTY));
        return lines.stream().map(Component::getString).toList();
    }
}
