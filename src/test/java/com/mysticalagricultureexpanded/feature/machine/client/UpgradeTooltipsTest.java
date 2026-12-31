package com.mysticalagricultureexpanded.feature.machine.client;

import com.blakebr0.mysticalagriculture.client.screen.EssenceFurnaceScreen;
import com.blakebr0.mysticalagriculture.client.screen.HarvesterScreen;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.mysticalagricultureexpanded.testing.TestClient;
import com.mysticalagricultureexpanded.testing.TestGui;
import com.mysticalagricultureexpanded.testing.TestLevel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What machine upgrade tooltips and a machine's empty upgrade slot say while its screen is open. */
class UpgradeTooltipsTest {
    private static final TooltipFlag SHIFT = new TooltipFlag() {
        @Override
        public boolean isAdvanced() {
            return false;
        }

        @Override
        public boolean isCreative() {
            return false;
        }

        @Override
        public boolean hasShiftDown() {
            return true;
        }
    };

    private static final IEventBus BUS = BusBuilder.builder().build();

    @BeforeAll
    static void setUp() {
        TestGui.install();
        UpgradeTooltips.register(BUS);
    }

    @AfterEach
    void closeScreen() {
        TestScreens.close();
        TestLevel.leave();
    }

    @Test
    void showsWhatAnUpgradeMakesOfTheEssenceFurnace() {
        openFurnace();

        assertEquals(List.of(
                "Inferium Machine Upgrade",
                "Operation Speed: 1.2x (200 → 166 ticks)",
                "Fuel Usage: 2x (20 → 40 FE/t)",
                "Energy per Operation: 4,000 → 6,640 FE",
                "Fuel Capacity: 2x (80,000 → 160,000 FE)",
                "Area: +1"
        ), strings(tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)));

        assertEquals(List.of(
                "Awakened Machine Supremium Upgrade",
                "Operation Speed: 200x (200 → 1 ticks)",
                "Fuel Usage: 96x (20 → 1,920 FE/t)",
                "Energy per Operation: 4,000 → 1,920 FE",
                "Fuel Capacity: 7x (80,000 → 560,000 FE)",
                "Area: +6"
        ), strings(tooltip(ModItems.AWAKENED_SUPREMIUM_UPGRADE.get(), SHIFT)));
    }

    @Test
    void showsWhatAnUpgradeMakesOfTheHarvester() {
        openHarvester();

        assertEquals(List.of(
                "Inferium Machine Upgrade",
                "Operation Speed: 1.2x (101 → 84 ticks)",
                "Fuel Usage: 2x (40 → 80 FE per operation)",
                "Fuel Capacity: 2x (80,000 → 160,000 FE)",
                "Area: +1 (3×3 → 5×5)"
        ), strings(tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), "no energy line: its fuel usage is already per operation");

        assertEquals(List.of(
                "Awakened Machine Supremium Upgrade",
                "Operation Speed: 200x (101 → 1 ticks)",
                "Fuel Usage: 96x (40 → 3,840 FE per operation)",
                "Fuel Capacity: 7x (80,000 → 560,000 FE)",
                "Area: +6 (3×3 → 15×15)"
        ), strings(tooltip(ModItems.AWAKENED_SUPREMIUM_UPGRADE.get(), SHIFT)));
    }

    @Test
    void colorsTheValueAfterTheUpgradeInTheTiersColor() {
        openFurnace();
        var speed = tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT).get(1);

        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.WHITE), colorOf(speed, "200"), "before");
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.YELLOW), colorOf(speed, "166"), "after, in Inferium's yellow");

        var supremium = tooltip(ModItems.SUPREMIUM_UPGRADE.get(), SHIFT);
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.RED), colorOf(supremium.get(3), "4,800"), "energy after, in Supremium's red");
    }

    @Test
    void strikesOutTheAreaOnAMachineWithout() {
        openFurnace();
        var area = tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT).getLast();

        var styles = new ArrayList<Style>();
        area.visit((style, text) -> {
            if (!text.isEmpty())
                styles.add(style);
            return Optional.empty();
        }, Style.EMPTY);
        assertTrue(!styles.isEmpty() && styles.stream().allMatch(style -> style.isStrikethrough()
                && TextColor.fromLegacyFormat(ChatFormatting.DARK_GRAY).equals(style.getColor())), "all of it: " + styles);
    }

    @Test
    void leavesTheTooltipAsItIsWithoutShift() {
        openFurnace();
        assertEquals(strings(maTooltip(ModItems.INFERIUM_UPGRADE.get(), TooltipFlag.NORMAL)),
                strings(tooltip(ModItems.INFERIUM_UPGRADE.get(), TooltipFlag.NORMAL)));
    }

    @Test
    void leavesTheTooltipAsItIsWithNoMachineOpen() {
        assertEquals(strings(maTooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), strings(tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), "no screen");

        TestScreens.show(EssenceFurnaceScreen.class);
        assertEquals(strings(maTooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), strings(tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), "no level");

        TestLevel.enter();
        assertEquals(strings(maTooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), strings(tooltip(ModItems.INFERIUM_UPGRADE.get(), SHIFT)), "no machine there");
    }

    @Test
    void leavesOtherItemsAlone() {
        openFurnace();
        assertEquals(strings(maTooltip(Items.DIAMOND, SHIFT)), strings(tooltip(Items.DIAMOND, SHIFT)));
    }

    @Test
    void showsTheMachinesStatsOverItsEmptyUpgradeSlot() {
        var furnace = openFurnace();
        assertEquals(List.of(
                "Machine Upgrade",
                "Without an upgrade:",
                "Operation Time: 200 ticks",
                "Fuel Usage: 20 FE/t",
                "Energy per Operation: 4,000 FE",
                "Fuel Capacity: 80,000 FE"
        ), hoverSlot(furnace, 0));

        TestScreens.close();
        var harvester = openHarvester();
        assertEquals(List.of(
                "Machine Upgrade",
                "Without an upgrade:",
                "Operation Time: 101 ticks",
                "Fuel Usage: 40 FE per operation",
                "Fuel Capacity: 80,000 FE",
                "Area: 3×3"
        ), hoverSlot(harvester, 0));
    }

    @Test
    void showsNothingOverTheSlotOnceItHoldsAnUpgradeOrOneIsCarried() {
        var screen = openFurnace();
        screen.getMenu().getSlot(0).set(new ItemStack(ModItems.INFERIUM_UPGRADE.get()));
        assertEquals(List.of(), hoverSlot(screen, 0), "the upgrade's own tooltip shows");

        screen.getMenu().getSlot(0).set(ItemStack.EMPTY);
        screen.getMenu().setCarried(new ItemStack(ModItems.INFERIUM_UPGRADE.get()));
        assertEquals(List.of(), hoverSlot(screen, 0), "about to be put in");
    }

    @Test
    void showsNothingOverOtherSlotsOrNoSlot() {
        var screen = openFurnace();
        assertEquals(List.of(), hoverSlot(screen, 1));
        assertEquals(List.of(), hover(screen, null));
    }

    @Test
    void showsNothingOverTheSlotWithoutTheMachine() {
        var screen = TestScreens.show(EssenceFurnaceScreen.class);
        assertEquals(List.of(), hoverSlot(screen, 0), "no level");
        TestLevel.enter();
        assertEquals(List.of(), hoverSlot(screen, 0), "no machine there");
    }

    private static AbstractContainerScreen<?> openFurnace() {
        return open(SideSquareTest.furnace(net.minecraft.core.Direction.NORTH), EssenceFurnaceScreen.class);
    }

    private static AbstractContainerScreen<?> openHarvester() {
        return open(MachineTabTest.harvester(), HarvesterScreen.class);
    }

    private static AbstractContainerScreen<?> open(BlockEntity tile, Class<? extends com.blakebr0.cucumber.client.screen.BaseContainerScreen<?>> screenClass) {
        TestLevel.enter(tile);
        return TestScreens.show(screenClass);
    }

    /** MA's tooltip for the item, as the game would show it with our handler. */
    private static List<Component> tooltip(Item item, TooltipFlag flag) {
        var stack = new ItemStack(item);
        var lines = new ArrayList<>(maTooltip(item, flag));
        BUS.post(new ItemTooltipEvent(stack, null, lines, flag, Item.TooltipContext.EMPTY));
        return lines;
    }

    private static List<Component> maTooltip(Item item, TooltipFlag flag) {
        return new ItemStack(item).getTooltipLines(Item.TooltipContext.EMPTY, null, flag);
    }

    private static List<String> hoverSlot(AbstractContainerScreen<?> screen, int index) {
        return hover(screen, screen.getMenu().getSlot(index));
    }

    /** The tooltip set for the frame with the mouse over this slot. */
    private static List<String> hover(AbstractContainerScreen<?> screen, net.minecraft.world.inventory.@Nullable Slot slot) {
        TestClient.setField(AbstractContainerScreen.class, screen, "hoveredSlot", slot);
        var state = new GuiRenderState();
        var gfx = new GuiGraphicsExtractor(Minecraft.getInstance(), state, 0, 0);
        BUS.post(new ScreenEvent.Render.Foreground(screen, gfx, 0, 0, 0));
        return new TestGui.Drawn(state, gfx).tooltip();
    }

    private static List<String> strings(List<Component> lines) {
        return lines.stream().map(Component::getString).toList();
    }

    /** The color of the first part of the line with exactly this text. */
    private static @Nullable TextColor colorOf(Component line, String text) {
        return line.visit((style, part) -> part.equals(text) ? Optional.ofNullable(style.getColor()) : Optional.empty(), Style.EMPTY).orElse(null);
    }
}
