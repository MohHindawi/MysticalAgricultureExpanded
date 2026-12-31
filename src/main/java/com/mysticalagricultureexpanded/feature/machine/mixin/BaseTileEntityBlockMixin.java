package com.mysticalagricultureexpanded.feature.machine.mixin;

import com.blakebr0.cucumber.block.BaseBlock;
import com.blakebr0.cucumber.block.BaseTileEntityBlock;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Tells a Cucumber block entity when a block next to it changes, so it drops the redstone signal it remembers
 * ({@link MachineRedstone}). Neither Cucumber, Mystical Agriculture nor Mystical Automation override
 * {@code neighborChanged} in their block entity blocks, so this adds the method.
 */
@Mixin(BaseTileEntityBlock.class)
public abstract class BaseTileEntityBlockMixin extends BaseBlock {
    private BaseTileEntityBlockMixin(Identifier id) {
        super(id, SoundType.STONE, 0, 0);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        MachineRedstone.onNeighborChanged(level, pos);
    }
}
