package com.mysticalagricultureexpanded.lib.sides;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A machine's item handler that spreads what goes into its input slots over every input slot that takes it, one item
 * at a time into the emptiest, with {@code Machines.spreadInputs}. Hoppers, pipes and NeoForge's own insert helpers
 * fill the first slot that takes an item before trying the next; a Crafter or Altarnator whose recipe has the same item
 * in four slots then waits for three full stacks and one more before its first craft.
 * <p>
 * Whichever input slot the caller asks for, the items go where they're spread to: the slots it asks for next then
 * get nothing more, so it doesn't matter in which order a pipe goes through them. The machine's own handler still
 * decides what each slot takes. Everything else is passed through.
 */
final class SpreadInputHandler implements ResourceHandler<ItemResource> {
    private final ResourceHandler<ItemResource> machine;
    private final MachineSlots slots;

    SpreadInputHandler(ResourceHandler<ItemResource> machine, MachineSlots slots) {
        this.machine = machine;
        this.slots = slots;
    }

    @Override
    public int size() {
        return this.machine.size();
    }

    @Override
    public ItemResource getResource(int index) {
        return this.machine.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.machine.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return this.machine.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return this.machine.isValid(index, resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (!this.slots.isInput(index))
            return this.machine.insert(index, resource, amount, transaction);

        return this.spread(resource, amount, transaction);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return this.machine.extract(index, resource, amount, transaction);
    }

    /** Puts each item into the input slot with the fewest that still takes it. */
    private int spread(ItemResource resource, int amount, TransactionContext transaction) {
        var size = this.size();
        var full = new boolean[size];
        var inserted = 0;

        while (inserted < amount) {
            var emptiest = this.emptiest(resource, full);
            if (emptiest < 0)
                break;

            if (this.machine.insert(emptiest, resource, 1, transaction) == 1)
                inserted++;
            else
                full[emptiest] = true;
        }

        return inserted;
    }

    /** The input slot holding the fewest of the resource, or nothing, that hasn't refused it yet; -1 if none. */
    private int emptiest(ItemResource resource, boolean[] full) {
        var emptiest = -1;
        var fewest = Long.MAX_VALUE;

        for (int i = 0; i < full.length; i++) {
            if (full[i] || !this.slots.isInput(i))
                continue;

            var held = this.machine.getResource(i);
            if (!held.isEmpty() && !held.equals(resource))
                continue;

            var amount = held.isEmpty() ? 0 : this.machine.getAmountAsLong(i);
            if (amount < fewest) {
                emptiest = i;
                fewest = amount;
            }
        }

        return emptiest;
    }
}
