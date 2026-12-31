package com.mysticalagricultureexpanded.feature.machine.sides;

import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.blakebr0.mysticalagriculture.util.RecipeIngredientCache;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.AutomationSidedMachines;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** The slots of each machine whose sides can be configured: every machine in {@code RedstoneMachines}. */
public final class SidedMachines {
    private static final Map<Class<? extends BlockEntity>, MachineSlots> MYSTICAL_AGRICULTURE = Map.of(
            EssenceFurnaceTileEntity.class, MachineSlots.builder(3).input(0).fuel(1).output(2)
                    .inputFilter(stack -> RecipeIngredientCache.INSTANCE.isValidInput(stack, RecipeType.SMELTING)).build(),
            ReprocessorTileEntity.class, MachineSlots.builder(3).input(0).fuel(1).output(2).build(),
            // Empty soul jars go into the slot full ones come out of
            SoulExtractorTileEntity.class, MachineSlots.builder(3).input(0, 2).fuel(1).output(2).build(),
            OreInfuserTileEntity.class, MachineSlots.builder(4).inputs(0, 1).fuel(2).output(3).build(),
            SouliumSpawnerTileEntity.class, MachineSlots.builder(2).input(0).fuel(1).build(),
            HarvesterTileEntity.class, MachineSlots.builder(16).fuel(0).outputs(1, 15).build()
    );

    private SidedMachines() { }

    /** The slots of this machine, or {@code null} if it isn't one. Exact classes only. */
    public static @Nullable MachineSlots slotsOf(BlockEntity tile) {
        return Lookup.SLOTS.get(tile.getClass());
    }

    /** Built on first use, after mod loading, so it can check whether Mystical Automation is installed. */
    private static final class Lookup {
        private static final Map<Class<? extends BlockEntity>, MachineSlots> SLOTS = build();

        private static Map<Class<? extends BlockEntity>, MachineSlots> build() {
            var slots = new HashMap<>(MYSTICAL_AGRICULTURE);
            if (ModConfigs.isAutomationInstalled())
                slots.putAll(AutomationSidedMachines.SLOTS);

            return Map.copyOf(slots);
        }
    }
}
