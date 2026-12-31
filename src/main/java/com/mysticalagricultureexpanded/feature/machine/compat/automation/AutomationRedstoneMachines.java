package com.mysticalagricultureexpanded.feature.machine.compat.automation;

import com.blakebr0.mysticalautomation.block.AwakeningAltarnatorBlock;
import com.blakebr0.mysticalautomation.block.CrafterBlock;
import com.blakebr0.mysticalautomation.block.EnchanternatorBlock;
import com.blakebr0.mysticalautomation.block.FarmerBlock;
import com.blakebr0.mysticalautomation.block.FertilizerBlock;
import com.blakebr0.mysticalautomation.block.InfuserBlock;
import com.blakebr0.mysticalautomation.block.InfusionAltarnatorBlock;
import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FarmerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
import com.mysticalagricultureexpanded.feature.machine.redstone.RedstoneMachines.Machine;

import java.util.List;

/** Mystical Automation's machines for {@code RedstoneMachines}. Only loaded when Mystical Automation is installed. */
public final class AutomationRedstoneMachines {
    public static final List<Machine> MACHINES = List.of(
            new Machine(FertilizerBlock.class, FertilizerTileEntity.class, true),
            new Machine(FarmerBlock.class, FarmerTileEntity.class, false),
            new Machine(InfuserBlock.class, InfuserTileEntity.class, false),
            new Machine(CrafterBlock.class, CrafterTileEntity.class, false),
            new Machine(InfusionAltarnatorBlock.class, InfusionAltarnatorTileEntity.class, false),
            new Machine(AwakeningAltarnatorBlock.class, AwakeningAltarnatorTileEntity.class, false),
            new Machine(EnchanternatorBlock.class, EnchanternatorTileEntity.class, false)
    );

    private AutomationRedstoneMachines() { }
}
