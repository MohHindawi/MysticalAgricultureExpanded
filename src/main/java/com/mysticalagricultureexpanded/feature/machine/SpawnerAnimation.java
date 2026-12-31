package com.mysticalagricultureexpanded.feature.machine;

import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Whether a Soulium Spawner spins its mob and shows its flame particles. MA does that on every client tick for every
 * spawner the client has loaded; vanilla spawners only while a player is near. With
 * {@code Machines.pauseFarSpawnerAnimation}, the Soulium Spawner does the same, within
 * {@code Machines.spawnerAnimationRange}. Spawning isn't affected.
 */
public final class SpawnerAnimation {
    private SpawnerAnimation() { }

    public static boolean animates(Level level, BlockPos pos) {
        if (!ModConfigs.machinesPauseFarSpawnerAnimation())
            return true;

        var center = pos.getCenter();
        return level.hasNearbyAlivePlayer(center.x, center.y, center.z, ModConfigs.spawnerAnimationRange());
    }
}
