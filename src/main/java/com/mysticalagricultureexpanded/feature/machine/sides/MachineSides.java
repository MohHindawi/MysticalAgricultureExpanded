package com.mysticalagricultureexpanded.feature.machine.sides;

import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Reads and changes machines' side configurations. */
public final class MachineSides {
    private MachineSides() { }

    /** The machine's side configuration, {@link SideConfig#DEFAULT} if nobody changed it. */
    public static SideConfig config(BlockEntity tile) {
        var config = tile.getExistingDataOrNull(MachineAttachments.SIDE_CONFIG);
        return config == null ? SideConfig.DEFAULT : config;
    }

    /**
     * Sets the machine's side configuration, saves it, sends it to the players who can see the machine and tells pipes
     * and cables next to it that its sides changed. Server only.
     */
    public static void setConfig(BlockEntity tile, SideConfig config) {
        if (config.isDefault())
            tile.removeData(MachineAttachments.SIDE_CONFIG);
        else
            tile.setData(MachineAttachments.SIDE_CONFIG, config);

        tile.setChanged();

        state(tile).wake();

        var level = tile.getLevel();
        if (level != null)
            level.invalidateCapabilities(tile.getBlockPos());
    }

    /**
     * Tells pipes and cables next to a machine with configured sides that its sides moved, when it turns: they hold on
     * to the handler of the side they were given, which is another side then. Server only.
     */
    public static void blockStateChanged(BlockEntity tile, BlockState old, BlockState now) {
        var level = tile.getLevel();
        if (level == null || level.isClientSide() || facing(old) == facing(now) || !ModConfigs.machinesSideConfiguration() || config(tile).allDefault())
            return;

        level.invalidateCapabilities(tile.getBlockPos());
    }

    /** The way a machine faces; every machine with sides has a horizontal facing. */
    public static Direction facing(BlockState state) {
        return state.hasProperty(HorizontalDirectionalBlock.FACING) ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }

    static MachineSideState state(BlockEntity tile) {
        return ((SideStateHolder) tile).mysticalagricultureexpanded$sideState();
    }
}
