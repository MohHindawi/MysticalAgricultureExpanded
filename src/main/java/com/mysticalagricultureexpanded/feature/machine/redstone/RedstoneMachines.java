package com.mysticalagricultureexpanded.feature.machine.redstone;

import com.blakebr0.mysticalagriculture.block.EssenceFurnaceBlock;
import com.blakebr0.mysticalagriculture.block.HarvesterBlock;
import com.blakebr0.mysticalagriculture.block.OreInfuserBlock;
import com.blakebr0.mysticalagriculture.block.ReprocessorBlock;
import com.blakebr0.mysticalagriculture.block.SoulExtractorBlock;
import com.blakebr0.mysticalagriculture.block.SouliumSpawnerBlock;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.AutomationRedstoneMachines;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** The machines that pause on a redstone signal (see {@link MachineRedstone}): the machine mixins, the redstone mode tab and the server's check of a new mode. */
public final class RedstoneMachines {
    /**
     * @param ownControl whether it pauses on redstone in its own mod, rather than through {@code Machines.redstoneControl}
     */
    public record Machine(Class<? extends Block> block, Class<? extends BlockEntity> tile, boolean ownControl) { }

    private static final List<Machine> MYSTICAL_AGRICULTURE = List.of(
            new Machine(HarvesterBlock.class, HarvesterTileEntity.class, true),
            new Machine(SouliumSpawnerBlock.class, SouliumSpawnerTileEntity.class, true),
            new Machine(EssenceFurnaceBlock.class, EssenceFurnaceTileEntity.class, false),
            new Machine(ReprocessorBlock.class, ReprocessorTileEntity.class, false),
            new Machine(SoulExtractorBlock.class, SoulExtractorTileEntity.class, false),
            new Machine(OreInfuserBlock.class, OreInfuserTileEntity.class, false)
    );

    private RedstoneMachines() { }

    /** MA's machines, plus Mystical Automation's when it's installed. */
    public static List<Machine> all() {
        return Lookup.ALL;
    }

    /** The machine this block entity belongs to, or {@code null} if it isn't one of them. Exact classes only. */
    public static @Nullable Machine byTile(BlockEntity tile) {
        return Lookup.BY_TILE.get(tile.getClass());
    }

    /** Built on first use, after mod loading, so it can check whether Mystical Automation is installed. */
    private static final class Lookup {
        private static final List<Machine> ALL = ModConfigs.isAutomationInstalled()
                ? Stream.concat(MYSTICAL_AGRICULTURE.stream(), AutomationRedstoneMachines.MACHINES.stream()).toList()
                : MYSTICAL_AGRICULTURE;

        private static final Map<Class<? extends BlockEntity>, Machine> BY_TILE = ALL.stream()
                .collect(Collectors.toUnmodifiableMap(Machine::tile, Function.identity()));
    }
}
