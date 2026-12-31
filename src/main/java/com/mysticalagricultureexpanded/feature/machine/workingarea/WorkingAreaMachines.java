package com.mysticalagricultureexpanded.feature.machine.workingarea;

import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.block.HarvesterBlock;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.AutomationWorkingAreas;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.machine.mixin.HarvesterTileEntityAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The machines that work on blocks around them, and so can show their working area: MA's Harvester and Soulium
 * Spawner, and Mystical Automation's Fertilizer when it's installed. The others only work on what's in their slots.
 */
public final class WorkingAreaMachines {
    /**
     * @param area      the area it works on now
     * @param showsNext whether it goes through its area in order, so it has a next block
     */
    public record Machine(Function<BlockEntity, WorkingArea> area, boolean showsNext) { }

    private WorkingAreaMachines() { }

    /** Whether this block entity is one of these machines. Exact classes only. */
    public static boolean has(BlockEntity tile) {
        return Lookup.MACHINES.containsKey(tile.getClass());
    }

    /**
     * The area this machine works on now, or {@code null} if it isn't one of these machines. Reads its upgrade, so
     * only right on the server, where the Harvester's client copy can be out of date.
     */
    public static @Nullable WorkingArea of(BlockEntity tile) {
        var machine = Lookup.MACHINES.get(tile.getClass());
        return machine != null ? machine.area().apply(tile) : null;
    }

    /** Whether this machine goes through its area in order, so its next block is shown. */
    public static boolean showsNext(BlockEntity tile) {
        var machine = Lookup.MACHINES.get(tile.getClass());
        return machine != null && machine.showsNext();
    }

    /** The range of a machine whose range is {@code baseRange} plus its upgrade's. */
    public static int range(IUpgradeableMachine machine, int baseRange) {
        var tier = machine.getMachineTier();
        return tier != null ? baseRange + tier.getAddedRange() : baseRange;
    }

    private static WorkingArea harvester(BlockEntity tile) {
        var harvester = (HarvesterTileEntity) tile;
        var range = range(harvester, HarvesterTileEntity.BASE_RANGE);
        var lastScanIndex = ((HarvesterTileEntityAccessor) harvester).mysticalagricultureexpanded$getLastScanIndex();
        return ScanSquare.of(tile.getBlockPos(), tile.getBlockState().getValue(HarvesterBlock.FACING), range, lastScanIndex);
    }

    /** It spawns mobs at a random block corner of the square around it, level with it, so there's no next block. */
    private static WorkingArea souliumSpawner(BlockEntity tile) {
        var radius = SouliumSpawnerTileEntity.SPAWN_RADIUS;
        var pos = tile.getBlockPos();
        return new WorkingArea(pos.offset(-radius, 0, -radius), pos.offset(radius, 0, radius), Optional.empty());
    }

    /** Built on first use, after mod loading, so it can check whether Mystical Automation is installed. */
    private static final class Lookup {
        private static final Map<Class<? extends BlockEntity>, Machine> MACHINES = build();

        private static Map<Class<? extends BlockEntity>, Machine> build() {
            var machines = new HashMap<Class<? extends BlockEntity>, Machine>();
            machines.put(HarvesterTileEntity.class, new Machine(WorkingAreaMachines::harvester, true));
            machines.put(SouliumSpawnerTileEntity.class, new Machine(WorkingAreaMachines::souliumSpawner, false));

            if (ModConfigs.isAutomationInstalled())
                machines.putAll(AutomationWorkingAreas.MACHINES);

            return Map.copyOf(machines);
        }
    }
}
