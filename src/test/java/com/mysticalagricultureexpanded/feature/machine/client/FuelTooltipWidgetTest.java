package com.mysticalagricultureexpanded.feature.machine.client;

import com.mysticalagricultureexpanded.testing.TestGui;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class FuelTooltipWidgetTest {
    private static final int X = 10;
    private static final int Y = 20;

    @BeforeAll
    static void setUp() {
        TestGui.install();
    }

    @Test
    void showsTheFuelLeftOverTheEmptyFuelSlot() {
        var drawn = TestGui.draw(widget(new Slot(new SimpleContainer(1), 0, 0, 0)), X + 4, Y + 4);
        assertEquals(List.of(), drawn.elements(), "draws nothing itself");
        assertEquals(List.of("1,600 FE"), drawn.tooltip());
    }

    @Test
    void leavesTheTooltipToTheFuelInTheSlot() {
        var slot = new Slot(new SimpleContainer(1), 0, 0, 0);
        slot.set(new ItemStack(Items.COAL));
        assertEquals(List.of(), TestGui.draw(widget(slot), X + 4, Y + 4).tooltip());
    }

    @Test
    void showsTheFuelLeftWithoutAFuelSlot() {
        assertEquals(List.of("1,600 FE"), TestGui.draw(widget(null), X + 4, Y + 4).tooltip());
    }

    @Test
    void showsNothingWithNoFuelLeft() {
        var empty = new FuelTooltipWidget(X, Y, 18, new Slot(new SimpleContainer(1), 0, 0, 0), () -> 0);
        assertEquals(List.of(), TestGui.draw(empty, X + 4, Y + 4).tooltip());
        assertEquals(List.of(), TestGui.draw(new FuelTooltipWidget(X, Y, 18, null, () -> 0), X + 4, Y + 4).tooltip());
    }

    @Test
    void showsNothingUnlessHovered() {
        assertEquals(List.of(), TestGui.draw(widget(null), X + 18, Y + 4).tooltip());
    }

    @Test
    void letsClicksThroughToTheSlot() {
        assertFalse(TestGui.click(widget(null), 0));
    }

    private static FuelTooltipWidget widget(@Nullable Slot fuel) {
        return new FuelTooltipWidget(X, Y, 18, fuel, () -> 1600);
    }
}
