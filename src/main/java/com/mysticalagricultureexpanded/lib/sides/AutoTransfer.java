package com.mysticalagricultureexpanded.lib.sides;

import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.lib.upgrade.UpgradeProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Moves items in and out of machines' configured sides, with {@code Machines.autoTransfer}: inputs and fuel are pulled
 * from the blocks next to sides that take them, and what the machine made is pushed into the blocks next to sides that
 * give it. Runs at the start of the machine's tick, so a machine paused by redstone keeps moving items.
 * <p>
 * To stay cheap: machines only move every {@code autoTransferInterval} ticks, spread over the ticks by position; a
 * side is skipped when the machine has no room or nothing to give; a machine that moved nothing waits up to
 * 8 times longer until a neighbor changes; only {@value #SCAN_LIMIT} slots of a
 * big neighbor are looked through per move; and between two machines, only the one pushing moves the items.
 */
public final class AutoTransfer {
    private static final int SCAN_LIMIT = 64;

    private AutoTransfer() { }

    /** Called at the start of each machine's tick. */
    public static void tick(Level level, BlockPos pos, BlockState blockState) {
        if (!(level instanceof ServerLevel serverLevel) || !ModConfigs.machinesSideConfiguration())
            return;

        var interval = ModConfigs.autoTransferInterval();
        var time = level.getGameTime();
        if (Math.floorMod(time + pos.hashCode(), interval) != 0)
            return;

        var tile = level.getBlockEntity(pos);
        if (tile == null || SidedMachines.slotsOf(tile) == null)
            return;

        var config = MachineSides.config(tile);
        if (config.allDefault())
            return;

        var state = MachineSides.state(tile);
        var facing = MachineSides.facing(blockState);
        // Pipes next to it hold on to the side they were given, which is another side once the machine turns
        if (state.turned(facing))
            level.invalidateCapabilities(pos);

        if (!ModConfigs.machinesAutoTransfer() || !config.autoInput() && !config.autoOutput() || state.isWaiting(time))
            return;

        var moved = transfer(serverLevel, pos, blockState, tile, config, state, facing);
        state.scheduleNext(time, interval, moved);
    }

    private static boolean transfer(ServerLevel level, BlockPos pos, BlockState blockState, BlockEntity tile, SideConfig config,
                                    MachineSideState state, Direction facing) {
        var budgets = Budgets.of(tile);
        var moved = false;

        for (var side : RelativeSide.values()) {
            var mode = config.mode(side);
            var pulls = config.autoInput() && mode.takesItems();
            var pushes = config.autoOutput() && mode.givesOutputs();
            if (!pulls && !pushes)
                continue;

            var direction = side.toDirection(facing);
            if (!(level.getCapability(Capabilities.Item.BLOCK, pos, blockState, tile, direction) instanceof SideItemHandler own))
                continue;

            if (pulls)
                moved |= pull(level, pos, tile, state, direction, own, mode.takesFuel() ? budgets.fuel() : budgets.input());
            if (pushes)
                moved |= push(level, pos, tile, state, direction, own, budgets.output());
        }

        return moved;
    }

    private static boolean pull(ServerLevel level, BlockPos pos, BlockEntity tile, MachineSideState state, Direction direction,
                                SideItemHandler own, int budget) {
        if (own.mode().takesFuel() ? !own.canTakeFuel() : !own.canTakeInputs())
            return false;

        var source = state.neighbor(level, pos, direction, tile);
        // Another machine's side that gives nothing, or that pushes into this one itself
        if (source == null || source instanceof SideItemHandler other && (!other.mode().givesOutputs() || other.autoPushes()))
            return false;

        return pullFrom(source, own, budget, state, direction) > 0;
    }

    private static boolean push(ServerLevel level, BlockPos pos, BlockEntity tile, MachineSideState state, Direction direction,
                                SideItemHandler own, int budget) {
        if (!own.hasOutputs())
            return false;

        var target = state.neighbor(level, pos, direction, tile);
        if (target == null || target instanceof SideItemHandler other && !other.mode().takesItems())
            return false;

        return ResourceHandlerUtil.moveStacking(own, target, _ -> true, budget, null) > 0;
    }

    /**
     * Moves up to {@code budget} items from a neighbor into the machine, looking through at most {@value #SCAN_LIMIT}
     * of its slots, and going on from there next time.
     */
    private static int pullFrom(ResourceHandler<ItemResource> from, ResourceHandler<ItemResource> to, int budget,
                                MachineSideState state, Direction direction) {
        var size = from.size();
        if (size == 0)
            return 0;

        var big = size > SCAN_LIMIT;
        var start = big ? state.cursor(direction) % size : 0;
        var scanned = 0;
        var moved = 0;

        try (var transaction = Transaction.openRoot()) {
            while (scanned < Math.min(size, SCAN_LIMIT) && moved < budget) {
                var index = (start + scanned++) % size;
                var resource = from.getResource(index);
                if (resource.isEmpty())
                    continue;

                try (var move = Transaction.open(transaction)) {
                    var inserted = ResourceHandlerUtil.insertStacking(to, resource, Math.min(budget - moved, from.getAmountAsInt(index)), move);
                    if (inserted == 0 || from.extract(index, resource, inserted, move) != inserted)
                        continue;

                    move.commit();
                    moved += inserted;
                }
            }

            transaction.commit();
        }

        // Once the budget runs out, the slot it ran out on may have more left
        if (big)
            state.setCursor(direction, (start + scanned - (moved >= budget ? 1 : 0)) % size);

        return moved;
    }

    /** How many items a machine moves per side in one move, faster with an upgrade so a fast machine keeps up. */
    private record Budgets(int input, int fuel, int output) {
        static Budgets of(BlockEntity tile) {
            var inputs = ModConfigs.autoInputItems();
            var outputs = ModConfigs.autoOutputItems();
            var tier = tile instanceof IUpgradeableMachine machine ? machine.getMachineTier() : null;
            if (tier == null || !ModConfigs.autoTransferScalesWithUpgrades())
                return new Budgets(inputs, inputs, outputs);

            var speed = speed(tile, tier);
            return new Budgets(scale(inputs, speed), scale(inputs, tier.getFuelUsageMultiplier()), scale(outputs, speed));
        }

        /** How many times faster the upgrade makes the machine. */
        private static double speed(BlockEntity tile, MachineUpgradeTier tier) {
            var profile = UpgradeProfiles.of(tile);
            return profile == null ? 1 : (double) profile.ticks(null) / Math.max(1, profile.ticks(tier));
        }

        private static int scale(int items, double factor) {
            return (int) Math.min(Integer.MAX_VALUE, Math.ceil(items * Math.max(1, factor)));
        }
    }
}
