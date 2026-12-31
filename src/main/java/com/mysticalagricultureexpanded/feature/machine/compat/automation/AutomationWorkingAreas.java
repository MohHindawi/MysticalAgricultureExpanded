package com.mysticalagricultureexpanded.feature.machine.compat.automation;

import com.blakebr0.mysticalautomation.block.FertilizerBlock;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.mixin.FertilizerTileEntityAccessor;
import com.mysticalagricultureexpanded.feature.machine.workingarea.ScanSquare;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingArea;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaMachines;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaMachines.Machine;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Map;

/** Mystical Automation's machines for {@code WorkingAreaMachines}. Only loaded when Mystical Automation is installed. */
public final class AutomationWorkingAreas {
    public static final Map<Class<? extends BlockEntity>, Machine> MACHINES = Map.of(
            FertilizerTileEntity.class, new Machine(AutomationWorkingAreas::fertilizer, true)
    );

    private AutomationWorkingAreas() { }

    private static WorkingArea fertilizer(BlockEntity tile) {
        var fertilizer = (FertilizerTileEntity) tile;
        var range = WorkingAreaMachines.range(fertilizer, FertilizerTileEntity.BASE_RANGE);
        var lastScanIndex = ((FertilizerTileEntityAccessor) fertilizer).mysticalagricultureexpanded$getLastScanIndex();
        return ScanSquare.of(tile.getBlockPos(), tile.getBlockState().getValue(FertilizerBlock.FACING), range, lastScanIndex);
    }
}
