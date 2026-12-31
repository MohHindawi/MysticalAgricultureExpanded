package com.mysticalagricultureexpanded.feature.machine.compat.automation;

import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FarmerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
import com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeProfile;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Map;

import static com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeTiming.EACH_TICK;
import static com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeTiming.EACH_TICK_PER_STAGE;
import static com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeTiming.EACH_TICK_THEN_FINISH;
import static com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeTiming.PER_OPERATION;

/** Mystical Automation's machines for {@code UpgradeProfiles}. Only loaded when Mystical Automation is installed. */
public final class AutomationUpgradeProfiles {
    public static final Map<Class<? extends BlockEntity>, UpgradeProfile> PROFILES = Map.of(
            FarmerTileEntity.class, UpgradeProfile.of(EACH_TICK_PER_STAGE, FarmerTileEntity.OPERATION_TIME,
                    FarmerTileEntity.FUEL_USAGE, FarmerTileEntity.FUEL_CAPACITY),
            FertilizerTileEntity.class, UpgradeProfile.withArea(PER_OPERATION, FertilizerTileEntity.OPERATION_TIME,
                    FertilizerTileEntity.FUEL_USAGE, FertilizerTileEntity.FUEL_CAPACITY, FertilizerTileEntity.BASE_RANGE),
            InfuserTileEntity.class, UpgradeProfile.of(EACH_TICK_THEN_FINISH, InfuserTileEntity.OPERATION_TIME,
                    InfuserTileEntity.FUEL_USAGE, InfuserTileEntity.FUEL_CAPACITY),
            CrafterTileEntity.class, UpgradeProfile.of(EACH_TICK, CrafterTileEntity.OPERATION_TIME,
                    CrafterTileEntity.FUEL_USAGE, CrafterTileEntity.FUEL_CAPACITY),
            InfusionAltarnatorTileEntity.class, UpgradeProfile.of(EACH_TICK, InfusionAltarnatorTileEntity.OPERATION_TIME,
                    InfusionAltarnatorTileEntity.FUEL_USAGE, InfusionAltarnatorTileEntity.FUEL_CAPACITY),
            AwakeningAltarnatorTileEntity.class, UpgradeProfile.of(EACH_TICK, AwakeningAltarnatorTileEntity.OPERATION_TIME,
                    AwakeningAltarnatorTileEntity.FUEL_USAGE, AwakeningAltarnatorTileEntity.FUEL_CAPACITY),
            EnchanternatorTileEntity.class, UpgradeProfile.of(EACH_TICK, EnchanternatorTileEntity.OPERATION_TIME,
                    EnchanternatorTileEntity.FUEL_USAGE, EnchanternatorTileEntity.FUEL_CAPACITY)
    );

    private AutomationUpgradeProfiles() { }
}
