package com.mysticalagricultureexpanded.lib;

import com.mysticalagricultureexpanded.block.DenseGrowthAcceleratorBlock;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/** How runs of Dense Growth Accelerators are ticked. Slots are counted as described in {@link DenseAcceleratorStack}. */
public enum DenseAcceleratorKind implements AcceleratorRun.Kind {
    INSTANCE;

    @Override
    public boolean isMember(BlockState state) {
        return state.getBlock() instanceof DenseGrowthAcceleratorBlock;
    }

    @Override
    public int range(BlockState member) {
        return member.getBlock() instanceof DenseGrowthAcceleratorBlock block && block.isEnabled() ? block.getRange() : 0;
    }

    @Override
    public int firstSlotY(BlockGetter level, BlockPos plant) {
        return DenseAcceleratorStack.firstSlotY(level, plant);
    }

    @Override
    public int slots(int range) {
        return range;
    }

    @Override
    public int randomTicksPerMember() {
        return ModConfigs.DENSE_ACCELERATOR_RANDOM_TICKS.get();
    }

    @Override
    public boolean mayBoost(BlockGetter level, BlockPos plant) {
        return true;
    }

    @Override
    public boolean glows() {
        return ModConfigs.DENSE_ACCELERATOR_GLOW.get();
    }

    @Override
    public boolean skipsGrownPlants() {
        return true;
    }
}
