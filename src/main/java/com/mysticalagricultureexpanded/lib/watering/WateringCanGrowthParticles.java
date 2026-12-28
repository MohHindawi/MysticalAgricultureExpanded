package com.mysticalagricultureexpanded.lib.watering;

import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.init.ModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The sparkles a watering can shows on the plants it gives a growth tick to, so a player can see which plants it
 * reaches. A filled can, while used, randomly ticks every plant around the block it points at now and then
 * (Cucumber's {@code BaseWateringCanItem.doWater}); {@code BaseWateringCanItemMixin} calls {@link #shows} before each
 * of those ticks and {@link #show} after it.
 * <p>
 * The sparkle is bone meal's, smaller, fewer and pink like MA's Fertilized Essence by default
 * ({@code ModParticleTypes.WATERING_CAN_GROWTH}). MA's fertilizers have no look of their own: they send bone meal's
 * level event.
 */
public final class WateringCanGrowthParticles {
    /** Spread of the sparkles across the block, either way from its centre, as bone meal's. */
    public static final double SPREAD = 0.25;
    /** Speed of the sparkles, as bone meal's. */
    private static final double SPEED = 0.02;

    private WateringCanGrowthParticles() { }

    /**
     * Whether the block the can is about to tick gets sparkles: with {@code particlesOnlyOnGrowingPlants}, a plant
     * that grows on its own (a crop, sapling, stem, berry bush, chorus flower...) and isn't fully grown, which is when
     * a random tick does something to it; without it, every block the can ticks.
     */
    public static boolean shows(BlockState state) {
        if (!ModConfigs.wateringCansShowGrowthParticles())
            return false;

        if (!ModConfigs.wateringCanParticlesOnlyOnGrowingPlants())
            return true;

        return isPlant(state) && state.isRandomlyTicking();
    }

    /** Sends the sparkles on the block at {@code pos} to the players near it. */
    public static void show(ServerLevel level, BlockPos pos) {
        double height = height(level, pos);
        level.sendParticles(ModParticleTypes.WATERING_CAN_GROWTH.get(),
                pos.getX() + 0.5, pos.getY() + height / 2, pos.getZ() + 0.5,
                ModConfigs.wateringCanParticleCount(), SPREAD, height / 4, SPREAD, SPEED);
    }

    /**
     * Whether the block is a plant rather than ground: a bone meal target that grows itself (not grass, moss or nylium,
     * which spread onto the blocks around them), or the chorus flower. Of the two blocks the can ticks besides bone
     * meal targets, mycelium is ground.
     */
    private static boolean isPlant(BlockState state) {
        if (state.getBlock() instanceof BonemealableBlock bonemealable)
            return bonemealable.getType() == BonemealableBlock.Type.GROWER;

        return state.is(Blocks.CHORUS_FLOWER);
    }

    /** How high the block's shape reaches, so the sparkles sit on a young crop as on a tall one. */
    private static double height(BlockGetter level, BlockPos pos) {
        return height(level.getBlockState(pos).getShape(level, pos));
    }

    /** The height a block of this shape counts as: its top, at least a quarter block, or a whole block with no shape. */
    public static double height(VoxelShape shape) {
        return shape.isEmpty() ? 1.0 : Math.max(shape.max(Direction.Axis.Y), 0.25);
    }
}
