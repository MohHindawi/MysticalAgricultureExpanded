package com.mysticalagricultureexpanded.feature.machine.upgrade;

import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.compat.automation.AutomationUpgradeProfiles;
import com.mysticalagricultureexpanded.config.ModConfigs;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

import static com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeTiming.EACH_TICK;
import static com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeTiming.PER_OPERATION_AFTER_TIME;

/** The {@link UpgradeProfile} of each machine that takes a machine upgrade, for the upgrade tooltips. */
public final class UpgradeProfiles {
    private UpgradeProfiles() { }

    /** The profile of this block entity's machine, or {@code null} if it isn't one of them. Exact classes only. */
    public static @Nullable UpgradeProfile of(BlockEntity tile) {
        return Lookup.PROFILES.get(tile.getClass());
    }

    /** Built on first use, after mod loading, so it can check whether Mystical Automation is installed. */
    private static final class Lookup {
        private static final Map<Class<? extends BlockEntity>, UpgradeProfile> PROFILES = build();

        private static Map<Class<? extends BlockEntity>, UpgradeProfile> build() {
            var profiles = new HashMap<Class<? extends BlockEntity>, UpgradeProfile>();
            profiles.put(EssenceFurnaceTileEntity.class, UpgradeProfile.of(EACH_TICK, EssenceFurnaceTileEntity.OPERATION_TIME,
                    EssenceFurnaceTileEntity.FUEL_USAGE, EssenceFurnaceTileEntity.FUEL_CAPACITY));
            profiles.put(ReprocessorTileEntity.class, UpgradeProfile.of(EACH_TICK, ReprocessorTileEntity.OPERATION_TIME,
                    ReprocessorTileEntity.FUEL_USAGE, ReprocessorTileEntity.FUEL_CAPACITY));
            profiles.put(SoulExtractorTileEntity.class, UpgradeProfile.of(EACH_TICK, SoulExtractorTileEntity.OPERATION_TIME,
                    SoulExtractorTileEntity.FUEL_USAGE, SoulExtractorTileEntity.FUEL_CAPACITY));
            profiles.put(OreInfuserTileEntity.class, UpgradeProfile.of(EACH_TICK, OreInfuserTileEntity.OPERATION_TIME,
                    OreInfuserTileEntity.FUEL_USAGE, OreInfuserTileEntity.FUEL_CAPACITY));
            profiles.put(SouliumSpawnerTileEntity.class, UpgradeProfile.of(EACH_TICK, SouliumSpawnerTileEntity.OPERATION_TIME,
                    SouliumSpawnerTileEntity.FUEL_USAGE, SouliumSpawnerTileEntity.FUEL_CAPACITY));
            profiles.put(HarvesterTileEntity.class, UpgradeProfile.withArea(PER_OPERATION_AFTER_TIME, HarvesterTileEntity.OPERATION_TIME,
                    HarvesterTileEntity.FUEL_USAGE, HarvesterTileEntity.FUEL_CAPACITY, HarvesterTileEntity.BASE_RANGE));

            if (ModConfigs.isAutomationInstalled())
                profiles.putAll(AutomationUpgradeProfiles.PROFILES);

            return Map.copyOf(profiles);
        }
    }
}
