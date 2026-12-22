package com.mysticalagricultureexpanded.lib.sides;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * What a machine with configured sides keeps while it's loaded: one item handler per side mode, so pipes and caches
 * get the same object back each time, and what {@link AutoTransfer} needs between moves. Never saved.
 */
public final class MachineSideState {
    private static final int MAX_BACK_OFF = 8;
    private static final int DIRECTIONS = Direction.values().length;

    private final Map<SideMode, SideItemHandler> handlers = new EnumMap<>(SideMode.class);
    @SuppressWarnings("unchecked")
    private final @Nullable BlockCapabilityCache<ResourceHandler<ItemResource>, @Nullable Direction>[] neighbors = new BlockCapabilityCache[DIRECTIONS];
    private final int[] cursors = new int[DIRECTIONS];
    private @Nullable Direction facing;
    private int backOff = 1;
    private long nextTransfer;

    SideItemHandler handler(SideMode mode, Supplier<SideItemHandler> factory) {
        return this.handlers.computeIfAbsent(mode, _ -> factory.get());
    }

    /** Whether the machine was turned since this was last asked; the first time it's seen it wasn't. */
    boolean turned(Direction facing) {
        var turned = this.facing != null && this.facing != facing;
        this.facing = facing;
        return turned;
    }

    /** The item handler of the block next to the machine in this direction, for its side facing the machine. */
    @Nullable ResourceHandler<ItemResource> neighbor(ServerLevel level, BlockPos pos, Direction direction, BlockEntity tile) {
        var cache = this.neighbors[direction.ordinal()];
        if (cache == null) {
            cache = BlockCapabilityCache.create(Capabilities.Item.BLOCK, level, pos.relative(direction), direction.getOpposite(),
                    () -> !tile.isRemoved(), this::wake);
            this.neighbors[direction.ordinal()] = cache;
        }

        return cache.getCapability();
    }

    /** Where to go on looking through a big neighbor's slots in this direction. */
    int cursor(Direction direction) {
        return this.cursors[direction.ordinal()];
    }

    void setCursor(Direction direction, int cursor) {
        this.cursors[direction.ordinal()] = cursor;
    }

    boolean isWaiting(long time) {
        return time < this.nextTransfer;
    }

    /** Sets when the next move is, waiting up to {@value #MAX_BACK_OFF} times longer each time nothing moved. */
    void scheduleNext(long time, int interval, boolean moved) {
        this.backOff = moved ? 1 : Math.min(this.backOff * 2, MAX_BACK_OFF);
        this.nextTransfer = time + (long) interval * this.backOff;
    }

    /** Moves again at the next chance: something next to the machine or its configuration changed. */
    void wake() {
        this.backOff = 1;
        this.nextTransfer = 0;
    }
}
