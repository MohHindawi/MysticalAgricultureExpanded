package com.mysticalagricultureexpanded.lib;

import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Redstone control for the machines of Mystical Agriculture and Mystical Automation.
 * <p>
 * MA's Harvester and Soulium Spawner and Automation's Fertilizer already pause while they get a redstone signal; the
 * other machines with a fuel slot ignore redstone. With {@code Machines.redstoneControl} those pause too: their work
 * check ({@code energy >= fuel usage}) fails while powered, so they keep burning fuel into their energy buffer, keep
 * their progress and show their off face, the same as when they run out of energy.
 * <p>
 * Checking the signal reads the 6 neighbors, and the neighbors of any solid one among them: 6 to 42 block reads, every
 * tick. With {@code Machines.cacheRedstoneSignal} the block entity remembers the result ({@link RedstoneSignalCache})
 * until a block next to it changes. Vanilla redstone always notifies the blocks it powers that way, which is also what
 * redstone lamps and pistons rely on.
 */
public final class MachineRedstone {
    private MachineRedstone() { }

    /** Whether the machine at this position gets a redstone signal, from its block entity's cache when that's on. */
    public static boolean isPowered(Level level, BlockPos pos) {
        if (ModConfigs.machinesCacheRedstoneSignal() && level.getBlockEntity(pos) instanceof RedstoneSignalCache cache)
            return cache.mysticalagricultureexpanded$hasNeighborSignal();

        return level.hasNeighborSignal(pos);
    }

    /**
     * Whether a redstone signal is pausing the machine at this position.
     *
     * @param ownControl whether the machine pauses on redstone in its own mod, rather than through
     *                   {@code Machines.redstoneControl}
     */
    public static boolean isPausedByRedstone(Level level, BlockPos pos, boolean ownControl) {
        return (ownControl || ModConfigs.machinesHaveRedstoneControl()) && isPowered(level, pos);
    }

    /** Called when a block next to a Cucumber block changes; drops the signal its block entity remembers. */
    public static void onNeighborChanged(Level level, BlockPos pos) {
        if (ModConfigs.machinesCacheRedstoneSignal() && level.getBlockEntity(pos) instanceof RedstoneSignalCache cache)
            cache.mysticalagricultureexpanded$forgetNeighborSignal();
    }
}
