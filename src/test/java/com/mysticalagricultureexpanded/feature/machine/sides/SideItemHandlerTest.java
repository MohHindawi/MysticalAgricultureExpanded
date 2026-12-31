package com.mysticalagricultureexpanded.feature.machine.sides;

import com.blakebr0.cucumber.inventory.CItemStacksHandler;
import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A configured side of a furnace-like machine: slot 0 input, 1 fuel, 2 output. */
class SideItemHandlerTest {
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int OUTPUT = 2;
    private static final MachineSlots SLOTS = MachineSlots.builder(3).input(INPUT).fuel(FUEL).output(OUTPUT)
            .inputFilter(stack -> !stack.is(Items.BARRIER)).build();

    private CItemStacksHandler inventory;

    @BeforeAll
    static void bindItems() {
        TestItems.bind();
    }

    @BeforeEach
    void newMachine() {
        this.inventory = CItemStacksHandler.create(3);
    }

    @Test
    void showsTheWholeInventory() {
        put(OUTPUT, Items.IRON_INGOT, 5);
        var side = this.side(SideMode.NONE);

        assertEquals(3, side.size());
        assertEquals(ItemResource.of(Items.IRON_INGOT), side.getResource(OUTPUT));
        assertEquals(5, side.getAmountAsLong(OUTPUT));
        assertEquals(64, side.getCapacityAsLong(OUTPUT, ItemResource.of(Items.IRON_INGOT)));
        assertTrue(side.isValid(INPUT, ItemResource.of(Items.RAW_IRON)));
        assertEquals(SideMode.NONE, side.mode());
    }

    @Test
    void inputSideTakesInputsThroughTheTop() {
        var top = CItemStacksHandler.create(3);
        var side = new SideItemHandler(this.tile(), this.inventory, SLOTS, SideMode.INPUT, top, this.inventory);

        assertEquals(4, insert(side, INPUT, Items.RAW_IRON, 4));
        assertEquals(4, top.getAmountAsInt(INPUT));
        assertEquals(0, this.inventory.getAmountAsInt(INPUT));
    }

    @Test
    void inputSideTriesTheFrontWhenTheTopRefuses() {
        assertEquals(4, insert(this.side(SideMode.INPUT, null), INPUT, Items.RAW_IRON, 4));
        assertEquals(4, this.inventory.getAmountAsInt(INPUT));
    }

    @Test
    void inputSideTakesOnlyWhatTheMachineAccepts() {
        assertEquals(0, insert(this.side(SideMode.INPUT), INPUT, Items.BARRIER, 1));
    }

    @Test
    void eachModeFillsOnlyItsSlots() {
        assertEquals(0, insert(this.side(SideMode.INPUT), FUEL, Items.COAL, 1));
        assertEquals(0, insert(this.side(SideMode.INPUT), OUTPUT, Items.RAW_IRON, 1));
        assertEquals(0, insert(this.side(SideMode.FUEL), INPUT, Items.RAW_IRON, 1));
        assertEquals(0, insert(this.side(SideMode.OUTPUT), INPUT, Items.RAW_IRON, 1));
        assertEquals(0, insert(this.side(SideMode.NONE), FUEL, Items.COAL, 1));

        assertEquals(3, insert(this.side(SideMode.FUEL), FUEL, Items.COAL, 3));
        assertEquals(1, insert(this.side(SideMode.INPUT_OUTPUT), INPUT, Items.RAW_IRON, 1));
    }

    @Test
    void fuelSideNeedsAFront() {
        var side = new SideItemHandler(this.tile(), this.inventory, SLOTS, SideMode.FUEL, this.inventory, null);
        assertEquals(0, insert(side, FUEL, Items.COAL, 3));
    }

    @Test
    void outputSideGivesOnlyOutputs() {
        put(INPUT, Items.RAW_IRON, 5);
        put(FUEL, Items.COAL, 5);
        put(OUTPUT, Items.IRON_INGOT, 5);

        assertEquals(0, extract(this.side(SideMode.OUTPUT), INPUT, Items.RAW_IRON, 5));
        assertEquals(0, extract(this.side(SideMode.OUTPUT), FUEL, Items.COAL, 5), "coal is still fuel");
        assertEquals(0, extract(this.side(SideMode.INPUT), OUTPUT, Items.IRON_INGOT, 5));
        assertEquals(3, extract(this.side(SideMode.OUTPUT), OUTPUT, Items.IRON_INGOT, 3));
        assertEquals(2, extract(this.side(SideMode.INPUT_OUTPUT), OUTPUT, Items.IRON_INGOT, 3));
    }

    @Test
    void hasOutputsOnlyWithSomethingInTheOutput() {
        var side = this.side(SideMode.OUTPUT);
        put(INPUT, Items.RAW_IRON, 5);
        put(FUEL, Items.COAL, 5);
        assertFalse(side.hasOutputs());

        put(OUTPUT, Items.IRON_INGOT, 1);
        assertTrue(side.hasOutputs());
    }

    @Test
    void canTakeInputsUntilTheInputSlotIsFull() {
        var side = this.side(SideMode.INPUT);
        assertTrue(side.canTakeInputs(), "empty");

        put(INPUT, Items.RAW_IRON, 63);
        assertTrue(side.canTakeInputs(), "one short of a stack");

        put(INPUT, Items.RAW_IRON, 64);
        assertFalse(side.canTakeInputs(), "full");

        put(INPUT, Items.ENDER_PEARL, 16);
        assertFalse(side.canTakeInputs(), "a full stack of something that stacks to 16");
    }

    @Test
    void canTakeFuelUntilTheFuelSlotIsFull() {
        var side = this.side(SideMode.FUEL);
        assertTrue(side.canTakeFuel());

        put(FUEL, Items.COAL, 64);
        assertFalse(side.canTakeFuel());
        assertTrue(side.canTakeInputs(), "the input slot is still empty");

        put(FUEL, Items.COAL, 10);
        assertTrue(side.canTakeFuel());
    }

    @Test
    void machineWithoutInputOrFuelSlotsTakesNothing() {
        var outputsOnly = MachineSlots.builder(3).outputs(0, 2).build();
        var side = new SideItemHandler(this.tile(), this.inventory, outputsOnly, SideMode.OUTPUT, this.inventory, this.inventory);

        assertFalse(side.canTakeInputs());
        assertFalse(side.canTakeFuel());
    }

    private SideItemHandler side(SideMode mode) {
        return this.side(mode, this.inventory);
    }

    private SideItemHandler side(SideMode mode, @Nullable ResourceHandler<ItemResource> top) {
        return new SideItemHandler(this.tile(), this.inventory, SLOTS, mode, top, this.inventory);
    }

    private FurnaceBlockEntity tile() {
        return new FurnaceBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
    }

    private void put(int slot, Item item, int count) {
        this.inventory.set(slot, ItemResource.of(item), count);
    }

    private static int insert(SideItemHandler side, int slot, Item item, int count) {
        try (var transaction = Transaction.openRoot()) {
            var inserted = side.insert(slot, ItemResource.of(item), count, transaction);
            transaction.commit();
            return inserted;
        }
    }

    private static int extract(SideItemHandler side, int slot, Item item, int count) {
        try (var transaction = Transaction.openRoot()) {
            var extracted = side.extract(slot, ItemResource.of(item), count, transaction);
            transaction.commit();
            return extracted;
        }
    }
}
