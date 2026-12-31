package com.mysticalagricultureexpanded.feature.machine.sides;

import com.mysticalagricultureexpanded.testing.TestItems;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** How auto-input takes items out of the block next to a machine. */
class AutoTransferPullTest {
    private static final Direction SIDE = Direction.NORTH;
    private static final int BUDGET = 16;

    private MachineSideState state;
    private ItemStacksResourceHandler machine;

    @BeforeAll
    static void bindItems() {
        TestItems.bind();
    }

    @BeforeEach
    void newMachine() {
        this.state = new MachineSideState();
        this.machine = new ItemStacksResourceHandler(1);
    }

    @Test
    void movesUpToTheBudgetFromTheFirstSlotsWithItems() {
        var chest = handler(27);
        put(chest, 2, Items.RAW_IRON, 10);
        put(chest, 5, Items.RAW_IRON, 10);

        assertEquals(BUDGET, AutoTransfer.pullFrom(chest, this.machine, BUDGET, this.state, SIDE));
        assertEquals(BUDGET, this.machine.getAmountAsInt(0));
        assertEquals(0, chest.getAmountAsInt(2));
        assertEquals(4, chest.getAmountAsInt(5));
        assertEquals(0, this.state.cursor(SIDE), "a neighbor this small is looked through from the start each time");
    }

    @Test
    void movesNothingFromANeighborWithoutSlots() {
        assertEquals(0, AutoTransfer.pullFrom(handler(0), this.machine, BUDGET, this.state, SIDE));
    }

    @Test
    void skipsWhatTheMachineCannotTake() {
        put(this.machine, 0, Items.COAL, 1);
        var chest = handler(3);
        put(chest, 0, Items.RAW_IRON, 10);
        put(chest, 1, Items.COAL, 5);

        assertEquals(5, AutoTransfer.pullFrom(chest, this.machine, BUDGET, this.state, SIDE));
        assertEquals(10, chest.getAmountAsInt(0));
        assertEquals(6, this.machine.getAmountAsInt(0));
    }

    @Test
    void looksThroughABigNeighborAFewSlotsAtATime() {
        var storage = handler(100);
        put(storage, 70, Items.RAW_IRON, 5);

        assertEquals(0, AutoTransfer.pullFrom(storage, this.machine, BUDGET, this.state, SIDE), "slot 70 is past the first 64");
        assertEquals(64, this.state.cursor(SIDE));
        assertEquals(0, this.state.cursor(Direction.SOUTH), "each side has its own place");

        assertEquals(5, AutoTransfer.pullFrom(storage, this.machine, BUDGET, this.state, SIDE));
        assertEquals((64 + 64) % 100, this.state.cursor(SIDE), "goes round to the first slots");
    }

    @Test
    void goesOnFromTheSlotTheBudgetRanOutOn() {
        var storage = handler(100);
        put(storage, 3, Items.RAW_IRON, 40);

        assertEquals(BUDGET, AutoTransfer.pullFrom(storage, this.machine, BUDGET, this.state, SIDE));
        assertEquals(3, this.state.cursor(SIDE));

        put(storage, 1, Items.RAW_IRON, 10);
        assertEquals(BUDGET, AutoTransfer.pullFrom(storage, this.machine, BUDGET, this.state, SIDE));
        assertEquals(8, storage.getAmountAsInt(3), "slot 3 again, not slot 1");
        assertEquals(10, storage.getAmountAsInt(1));
    }

    private static ItemStacksResourceHandler handler(int size) {
        return new ItemStacksResourceHandler(size);
    }

    private static void put(ItemStacksResourceHandler handler, int slot, Item item, int count) {
        handler.set(slot, ItemResource.of(item), count);
    }
}
