package com.mysticalagricultureexpanded.feature.accelerator;

import com.blakebr0.mysticalagriculture.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Rules shared by MA's Growth Accelerators and our Dense Growth Accelerators: what counts as a plant, the growth
 * cycle length, and the target search MA's accelerators use. Stack rules for dense accelerators live in
 * {@link DenseAcceleratorStack}, and how a run of either kind is ticked in {@link AcceleratorRun}.
 */
public final class GrowthAccelerators {
    private GrowthAccelerators() { }

    /** Whether accelerators can target the block at {@code pos}. Same check as MA's: anything bonemealable. */
    public static boolean isPlant(BlockGetter level, BlockPos pos) {
        return isPlant(level.getBlockState(pos));
    }

    public static boolean isPlant(BlockState state) {
        return state.getBlock() instanceof BonemealableBlock;
    }

    /** Whether a random tick can still do something to this plant (false once it's fully grown or turned into something else). */
    public static boolean isGrowing(BlockState plant) {
        return plant.getBlock() instanceof BonemealableBlock && plant.isRandomlyTicking();
    }

    /**
     * The plant a normal (MA) accelerator at {@code accelerator} boosts, or null if there is none. Same search as MA's
     * {@code GrowthAcceleratorBlock}: the first plant from 2 to {@code range + 2} blocks above it. That window is
     * {@code range + 1} blocks tall; a crux uses up the extra slot when there is one.
     */
    @Nullable
    public static BlockPos findTarget(BlockGetter level, BlockPos accelerator, int range) {
        return findPlant(level, accelerator, 2, range + 2);
    }

    /** The first plant from {@code from} to {@code to} blocks above {@code pos}, or null if there is none. */
    @Nullable
    public static BlockPos findPlant(BlockGetter level, BlockPos pos, int from, int to) {
        var cursor = pos.mutable();
        for (int dy = from; dy <= to; dy++) {
            cursor.setY(pos.getY() + dy);
            if (isPlant(level, cursor)) {
                return cursor.immutable();
            }
        }
        return null;
    }

    /**
     * Delay until the next accelerator cycle, in ticks. Same formula as MA's (roughly every {@code growthAcceleratorCooldown}
     * seconds from MA's config, with ±10% variance) so one dense accelerator matches nine normal ones exactly,
     * except that it never returns 0 (MA's can when the cooldown is set to 1).
     */
    public static int getTickRate() {
        double variance = Math.random() * (1.1 - 0.9) + 0.9;
        int seconds = (int) (ModConfigs.GROWTH_ACCELERATOR_COOLDOWN.get() * variance);
        return Math.max(1, seconds * 20);
    }
}
