package com.mysticalagricultureexpanded.lib;

import com.mysticalagricultureexpanded.block.DenseGrowthAcceleratorBlock;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.jspecify.annotations.Nullable;

/**
 * Which plant a Dense Growth Accelerator boosts, and the stack rules around it.
 * <p>
 * Each dense accelerator finds its plant the same way as MA's: the first plant from 2 to {@code range + 2} blocks
 * above it, looking through anything in between (other accelerators, gaps, a crux). It then boosts that plant only if
 * it's within range, counted in blocks below the plant's soil:
 * <ul>
 *     <li>the block directly under the soil is either a dense accelerator (the first slot) or a crux / gap, which
 *     costs nothing, so the first slot is the one below it;</li>
 *     <li>a dense accelerator with range {@code R} reaches the plant if it's within the first {@code R} slots.</li>
 * </ul>
 * So with the default config a full column gives exactly {@code 9 × R} random ticks per cycle, with or without a crux,
 * the same as a column of {@code 9 × R} normal accelerators of that tier with a crux. Without a crux, MA's normal
 * accelerators get one extra slot ({@code 9 × R + 1}); dense ones don't, since one slot is worth 9 ticks to them.
 * <p>
 * The top block of each unbroken run of dense accelerators is its <b>head</b>, which runs the whole run (see
 * {@link DenseGrowthAcceleratorBlock}). Runs separated by gaps work independently.
 */
public final class DenseAcceleratorStack {
    private DenseAcceleratorStack() { }

    public static boolean isDense(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof DenseGrowthAcceleratorBlock;
    }

    /** Whether the dense accelerator at {@code pos} is the top of its unbroken run. */
    public static boolean isHead(BlockGetter level, BlockPos pos) {
        return !isDense(level, pos.above());
    }

    /**
     * The plant a dense accelerator with {@code range} at {@code accelerator} would boost, or null if none is in range.
     * Doesn't check the config; use {@link DenseGrowthAcceleratorBlock#findPlant} for that.
     */
    @Nullable
    public static BlockPos findPlant(BlockGetter level, BlockPos accelerator, int range) {
        var plant = GrowthAccelerators.findTarget(level, accelerator, range);
        return plant != null && slotBelow(level, plant, accelerator) < range ? plant : null;
    }

    /**
     * Whether any enabled dense accelerator is boosting the plant at {@code plant}. When this is true, MA's normal
     * Growth Accelerators skip the plant (see {@code GrowthAcceleratorBlockMixin}). Checks every place one could be,
     * with the same {@link DenseGrowthAcceleratorBlock#findPlant} the accelerators use, so the two always agree.
     */
    public static boolean isBoosting(BlockGetter level, BlockPos plant) {
        var maxDistance = ModConfigs.maxDenseAcceleratorRange() + 2;

        for (int distance = 2; distance <= maxDistance; distance++) {
            var pos = plant.below(distance);

            if (level.getBlockState(pos).getBlock() instanceof DenseGrowthAcceleratorBlock block
                    && plant.equals(block.findPlant(level, pos))) {
                return true;
            }
        }

        return false;
    }

    /** Which slot under {@code plant} the accelerator is in, from 0 (see the class docs). */
    private static int slotBelow(BlockGetter level, BlockPos plant, BlockPos accelerator) {
        var underSoil = plant.below(2);
        var firstSlot = isDense(level, underSoil) ? underSoil : underSoil.below();
        return firstSlot.getY() - accelerator.getY();
    }
}
