package com.mysticalagricultureexpanded.feature.machine;

/**
 * A block entity whose client copy only needs to hear about a change of its active recipe. Added to MA's Soulium
 * Spawner by {@code SouliumSpawnerTileEntityMixin}.
 */
public interface RecipeSyncTracker {
    /** Whether the active recipe changed since this last returned true. Marks the current recipe as sent. */
    boolean mysticalagricultureexpanded$takeRecipeChange();
}
