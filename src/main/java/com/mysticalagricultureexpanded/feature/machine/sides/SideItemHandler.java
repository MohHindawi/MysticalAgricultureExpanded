package com.mysticalagricultureexpanded.feature.machine.sides;

import com.blakebr0.cucumber.inventory.CItemStacksHandler;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * What a configured side of a machine gives pipes and cables, and what the machine itself moves items through: the
 * machine's inventory, cut down to the slots its {@link SideMode} reaches.
 * <p>
 * Inputs and fuel go in through the machine's own top and front item handlers, so it still decides what fits where
 * (recipe inputs, fuel, empty soul jars). Outputs come out through its inventory's own extraction rule; the fuel slot
 * only gives what isn't fuel any more, like empty buckets.
 */
final class SideItemHandler implements ResourceHandler<ItemResource> {
    private final BlockEntity tile;
    private final CItemStacksHandler inventory;
    private final MachineSlots slots;
    private final SideMode mode;
    /** The machine's own handler for its top side, where inputs go in. */
    private final @Nullable ResourceHandler<ItemResource> top;
    /** The machine's own handler for its front side, where fuel goes in (and a few inputs, like empty soul jars). */
    private final @Nullable ResourceHandler<ItemResource> front;

    SideItemHandler(BlockEntity tile, CItemStacksHandler inventory, MachineSlots slots, SideMode mode,
                    @Nullable ResourceHandler<ItemResource> top, @Nullable ResourceHandler<ItemResource> front) {
        this.tile = tile;
        this.inventory = inventory;
        this.slots = slots;
        this.mode = mode;
        this.top = top;
        this.front = front;
    }

    @Override
    public int size() {
        return this.inventory.size();
    }

    @Override
    public ItemResource getResource(int index) {
        return this.inventory.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return this.inventory.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return this.inventory.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return this.inventory.isValid(index, resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (this.mode.takesInputs() && this.slots.isInput(index))
            return this.insertInput(index, resource, amount, transaction);

        if (this.mode.takesFuel() && this.slots.isFuel(index))
            return insert(this.front, index, resource, amount, transaction);

        return 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (!this.mode.givesOutputs())
            return 0;

        if (this.slots.isOutput(index))
            return this.inventory.extract(index, resource, amount, transaction);

        if (this.slots.isFuel(index) && !this.isFuel(index))
            return this.inventory.extract(index, resource, amount, transaction, true);

        return 0;
    }

    SideMode mode() {
        return this.mode;
    }

    /** Whether the machine pushes into the block next to this side itself, so that block needn't pull. */
    boolean autoPushes() {
        return this.mode.givesOutputs() && ModConfigs.machinesAutoTransfer() && MachineSides.config(this.tile).autoOutput();
    }

    /** Whether an input side may get anything in at all: the machine has room in one of its input slots. */
    boolean canTakeInputs() {
        for (int i = 0; i < this.inventory.size(); i++) {
            if (this.slots.isInput(i) && this.hasRoom(i))
                return true;
        }

        return false;
    }

    /** Whether a fuel side may get anything in at all. */
    boolean canTakeFuel() {
        for (int i = 0; i < this.inventory.size(); i++) {
            if (this.slots.isFuel(i) && this.hasRoom(i))
                return true;
        }

        return false;
    }

    /** Whether there's anything for an output side to give. */
    boolean hasOutputs() {
        for (int i = 0; i < this.inventory.size(); i++) {
            if (!this.inventory.getResource(i).isEmpty() && (this.slots.isOutput(i) || this.slots.isFuel(i) && !this.isFuel(i)))
                return true;
        }

        return false;
    }

    private int insertInput(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (!this.slots.acceptsInput(resource.toStack()))
            return 0;

        var inserted = insert(this.top, index, resource, amount, transaction);
        return inserted > 0 ? inserted : insert(this.front, index, resource, amount, transaction);
    }

    private boolean hasRoom(int index) {
        var resource = this.inventory.getResource(index);
        return resource.isEmpty() || this.inventory.getAmountAsLong(index) < this.inventory.getCapacityAsLong(index, resource);
    }

    private boolean isFuel(int index) {
        var level = this.tile.getLevel();
        return level == null || level.fuelValues().isFuel(this.inventory.getResource(index).toStack());
    }

    private static int insert(@Nullable ResourceHandler<ItemResource> handler, int index, ItemResource resource, int amount,
                              TransactionContext transaction) {
        return handler == null ? 0 : handler.insert(index, resource, amount, transaction);
    }
}
