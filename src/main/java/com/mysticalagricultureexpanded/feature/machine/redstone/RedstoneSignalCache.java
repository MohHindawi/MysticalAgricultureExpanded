package com.mysticalagricultureexpanded.feature.machine.redstone;

/**
 * A block entity that remembers whether its block gets a redstone signal, so it doesn't have to check its neighbors
 * every tick. Added to every Cucumber block entity by {@code BaseTileEntityRedstoneMixin}; the remembered value is
 * dropped whenever a block next to it changes (see {@link MachineRedstone#onNeighborChanged}).
 */
public interface RedstoneSignalCache {
    /** Whether the block gets a redstone signal. Checks the neighbors only when nothing is remembered. */
    boolean mysticalagricultureexpanded$hasNeighborSignal();

    /** Drops the remembered signal, so the next {@link #mysticalagricultureexpanded$hasNeighborSignal} checks again. */
    void mysticalagricultureexpanded$forgetNeighborSignal();
}
