package com.mysticalagricultureexpanded.lib.redstone;

import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.init.ModAttachmentTypes;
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
 */
public final class MachineRedstone {
    private MachineRedstone() { }

    /**
     * Whether redstone stops the machine at this position from working.
     *
     * @param ownControl whether the machine pauses on redstone in its own mod
     */
    public static boolean isPaused(Level level, BlockPos pos, boolean ownControl) {
        return status(level, pos, ownControl) != RedstoneStatus.ALLOWED;
    }

    /**
     * Whether redstone lets the machine at this position work, and if not, why.
     *
     * @param ownControl whether the machine pauses on redstone in its own mod
     */
    public static RedstoneStatus status(Level level, BlockPos pos, boolean ownControl) {
        var tile = level.getBlockEntity(pos);
        var mode = ModConfigs.redstoneControl().modeOf(tile, ownControl);
        return RedstoneStatus.of(mode, mode.readsSignal() && isPowered(level, pos, tile));
    }

    /** The mode the machine works by under full redstone control. */
    public static RedstoneMode modeOf(BlockEntity tile) {
        return RedstoneControl.FULL.modeOf(tile, false);
    }

    /** Sets the machine's mode, saves it and sends it to the players who can see the machine. Server only. */
    public static void setMode(BlockEntity tile, RedstoneMode mode) {
        tile.setData(ModAttachmentTypes.REDSTONE_MODE, mode);
        tile.syncData(ModAttachmentTypes.REDSTONE_MODE);
    }

    /** Called when a block next to a Cucumber block changes; drops the signal its block entity remembers. */
    public static void onNeighborChanged(Level level, BlockPos pos) {
        if (ModConfigs.machinesCacheRedstoneSignal() && level.getBlockEntity(pos) instanceof RedstoneSignalCache cache)
            cache.mysticalagricultureexpanded$forgetNeighborSignal();
    }

    /** Whether the machine gets a redstone signal, from its block entity's cache when that's on. */
    private static boolean isPowered(Level level, BlockPos pos, @Nullable BlockEntity tile) {
        if (ModConfigs.machinesCacheRedstoneSignal() && tile instanceof RedstoneSignalCache cache)
            return cache.mysticalagricultureexpanded$hasNeighborSignal();

        return level.hasNeighborSignal(pos);
    }
}
