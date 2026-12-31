package com.mysticalagricultureexpanded.feature.machine;

import com.blakebr0.cucumber.tileentity.BaseTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.mysticalagricultureexpanded.config.ModConfigs;

import java.util.Set;

/**
 * Decides whether a Cucumber block entity's {@code dispatchIfChanged} goes out (see {@code BaseTileEntityMixin}).
 * <p>
 * MA's machines mark themselves changed on every tick they run or burn fuel, so {@code dispatchIfChanged} sends their
 * whole saved data to every player within 64 blocks 20 times a second. That only matters for blocks whose client copy
 * is read:
 * <ul>
 *     <li>the machines in {@link #UNREAD_ON_CLIENT} have no renderer, no in-world info and a screen synced through its
 *     menu, so their client copy is never read and the dispatch is skipped;</li>
 *     <li>the Soulium Spawner's renderer and screen only use its recipe (the mob shown in the cage), so it dispatches
 *     only when that changes ({@link RecipeSyncTracker});</li>
 *     <li>everything else (altars, pedestals, other mods' blocks) dispatches as before.</li>
 * </ul>
 * Saving isn't affected, and clients still get the full data when the chunk loads and when the block state changes.
 */
public final class MachineClientSync {
    /** Exact classes, so a subclass that does read its client copy keeps its dispatches. */
    private static final Set<Class<?>> UNREAD_ON_CLIENT = Set.of(
            HarvesterTileEntity.class,
            EssenceFurnaceTileEntity.class,
            SoulExtractorTileEntity.class,
            ReprocessorTileEntity.class,
            OreInfuserTileEntity.class
    );

    private MachineClientSync() { }

    public static boolean shouldDispatch(BaseTileEntity tile) {
        if (!ModConfigs.machinesSkipUnusedClientSync())
            return true;

        if (UNREAD_ON_CLIENT.contains(tile.getClass()))
            return false;

        if (tile instanceof RecipeSyncTracker tracker)
            return tracker.mysticalagricultureexpanded$takeRecipeChange();

        return true;
    }
}
