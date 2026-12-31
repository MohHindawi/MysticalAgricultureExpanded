package com.mysticalagricultureexpanded.feature.accelerator;

import com.blakebr0.mysticalagriculture.block.GrowthAcceleratorBlock;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.accelerator.mixin.GrowthAcceleratorBlockAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * How runs of MA's own Growth Accelerators are ticked (see {@code GrowthAcceleratorBlockMixin}). Each one reaches the
 * first plant from 2 to {@code range + 2} blocks above it, exactly like in MA: counted from the block under the plant's
 * soil, that's {@code range + 1} slots.
 */
public enum NormalAcceleratorKind implements AcceleratorRun.Kind {
    INSTANCE;

    @Override
    public boolean isMember(BlockState state) {
        return state.getBlock() instanceof GrowthAcceleratorBlock;
    }

    /** Whether the accelerator at {@code pos} is the top of its unbroken run. */
    public boolean isHead(BlockGetter level, BlockPos pos) {
        return !this.isMember(level.getBlockState(pos.above()));
    }

    @Override
    public int range(BlockState member) {
        return member.getBlock() instanceof GrowthAcceleratorBlockAccessor accelerator ? accelerator.mysticalagricultureexpanded$getRange() : 0;
    }

    @Override
    public int firstSlotY(BlockGetter level, BlockPos plant) {
        return plant.getY() - 2;
    }

    @Override
    public int slots(int range) {
        return range + 1;
    }

    @Override
    public int randomTicksPerMember() {
        return 1;
    }

    /** Not when a Dense Growth Accelerator is boosting it and they override normal ones. */
    @Override
    public boolean mayBoost(BlockGetter level, BlockPos plant) {
        return !ModConfigs.denseAcceleratorsOverrideNormal() || !DenseAcceleratorStack.isBoosting(level, plant);
    }

    @Override
    public boolean glows() {
        return ModConfigs.acceleratorsGlow();
    }

    @Override
    public boolean skipsGrownPlants() {
        return ModConfigs.acceleratorsSkipGrownPlants();
    }
}
