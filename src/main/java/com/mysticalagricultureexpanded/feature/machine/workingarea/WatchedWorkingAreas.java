package com.mysticalagricultureexpanded.feature.machine.workingarea;

import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * The machines whose working area the player has turned on, on the client, with the areas the server sent for them
 * ({@code WorkingAreaPayload}). Main thread only. Empty while not connected.
 */
public final class WatchedWorkingAreas {
    /** Empty until the server's first area arrives. */
    private static final Map<BlockPos, Optional<WorkingArea>> AREAS = new HashMap<>();

    private WatchedWorkingAreas() { }

    public static boolean isWatching(BlockPos pos) {
        return AREAS.containsKey(pos);
    }

    public static void start(BlockPos pos) {
        AREAS.putIfAbsent(pos.immutable(), Optional.empty());
    }

    public static void stop(BlockPos pos) {
        AREAS.remove(pos);
    }

    /** The server's new area for a machine, or empty when it stopped showing it; ignored if the player turned it off. */
    public static void update(BlockPos pos, Optional<WorkingArea> area) {
        if (area.isEmpty())
            AREAS.remove(pos);
        else
            AREAS.computeIfPresent(pos, (key, old) -> area);
    }

    public static void clear() {
        AREAS.clear();
    }

    /** Each machine with its area, leaving out the ones the server hasn't sent yet. */
    public static void forEach(BiConsumer<BlockPos, WorkingArea> action) {
        AREAS.forEach((pos, area) -> area.ifPresent(value -> action.accept(pos, value)));
    }
}
