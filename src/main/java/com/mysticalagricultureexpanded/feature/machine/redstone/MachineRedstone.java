package com.mysticalagricultureexpanded.feature.machine.redstone;

import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/**
 * Redstone control for the machines of Mystical Agriculture and Mystical Automation ({@link RedstoneMachines}).
 * <p>
 * MA's Harvester and Soulium Spawner and Automation's Fertilizer already pause while they get a redstone signal; the
 * other machines with a fuel slot ignore redstone. What each machine does is decided by the {@link RedstoneControl}
 * the config picks: a mode per machine (full), pausing on a signal (basic), or as in their own mods. The machine
 * mixins ask {@link #isPaused}: the fuel machines' work check ({@code energy >= fuel usage}) fails while paused, so
 * they keep burning fuel into their energy buffer, keep their progress and show their off face, the same as when they
 * run out of energy; the three that already paused read it in place of their own signal check.
 * <p>
 * Checking the signal reads the 6 neighbors, and the neighbors of any solid one among them: 6 to 42 block reads, every
 * tick. With {@code Machines.cacheRedstoneSignal} the block entity remembers the result ({@link RedstoneSignalCache})
 * until a block next to it changes. Vanilla redstone always notifies the blocks it powers that way, which is also what
 * redstone lamps and pistons rely on. Modes that don't depend on the signal don't check it at all.
 * <p>
 * In {@link RedstoneMode#PULSE} the signal is only read when a block next to the machine changes: a signal turning on
 * charges the machine ({@link PulseState}), which then works until the machine mixins report a finished operation
 * ({@link #onOperationDone}).
 */
public final class MachineRedstone {
    private MachineRedstone() { }

    /**
     * Whether redstone stops the machine at this position from working.
     *
     * @param ownControl whether the machine pauses on redstone in its own mod
     */
    public static boolean isPaused(Level level, BlockPos pos, boolean ownControl) {
        var tile = level.getBlockEntity(pos);
        var mode = RedstoneControl.current().modeOf(tile, ownControl);

        if (mode.countsPulses())
            return tile == null || !pulseState(tile).charged();

        return !mode.allowsWork(mode.readsSignal() && isPowered(level, pos, tile));
    }

    /** Sets the machine's mode, saves it and sends it to the players who can see the machine. Server only. */
    public static void setMode(BlockEntity tile, RedstoneMode mode) {
        tile.setData(MachineAttachments.REDSTONE_MODE, mode);
        tile.syncData(MachineAttachments.REDSTONE_MODE);

        // A signal that's already on when pulse mode is picked isn't a pulse
        var level = tile.getLevel();
        if (mode.countsPulses() && level != null)
            tile.setData(MachineAttachments.PULSE_STATE, new PulseState(false, level.hasNeighborSignal(tile.getBlockPos())));
        else
            tile.removeData(MachineAttachments.PULSE_STATE);
    }

    /**
     * Called when a block next to a Cucumber block changes: drops the signal its block entity remembers, and charges a
     * machine in pulse mode if its signal just turned on.
     */
    public static void onNeighborChanged(Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);

        if (ModConfigs.machinesCacheRedstoneSignal() && tile instanceof RedstoneSignalCache cache)
            cache.mysticalagricultureexpanded$forgetNeighborSignal();

        if (!level.isClientSide() && tile != null && countsPulses(tile)) {
            var state = pulseState(tile);
            var next = state.withSignal(level.hasNeighborSignal(pos));

            if (!next.equals(state))
                tile.setData(MachineAttachments.PULSE_STATE, next);
        }
    }

    /**
     * Called by the machine mixins when the machine at this position finishes an operation; a machine in pulse mode
     * uses up its charge.
     */
    public static void onOperationDone(Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);

        if (tile != null && countsPulses(tile) && pulseState(tile).charged())
            tile.setData(MachineAttachments.PULSE_STATE, pulseState(tile).discharged());
    }

    /** Whether this is one of the machines and works by pulses. */
    private static boolean countsPulses(BlockEntity tile) {
        var machine = RedstoneMachines.byTile(tile);
        return machine != null && RedstoneControl.current().modeOf(tile, machine.ownControl()).countsPulses();
    }

    private static PulseState pulseState(BlockEntity tile) {
        var state = tile.getExistingDataOrNull(MachineAttachments.PULSE_STATE);
        return state != null ? state : PulseState.NONE;
    }

    /** Whether the machine gets a redstone signal, from its block entity's cache when that's on. */
    private static boolean isPowered(Level level, BlockPos pos, @Nullable BlockEntity tile) {
        if (ModConfigs.machinesCacheRedstoneSignal() && tile instanceof RedstoneSignalCache cache)
            return cache.mysticalagricultureexpanded$hasNeighborSignal();

        return level.hasNeighborSignal(pos);
    }
}
