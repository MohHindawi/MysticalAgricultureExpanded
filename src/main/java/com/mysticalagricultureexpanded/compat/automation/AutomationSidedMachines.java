package com.mysticalagricultureexpanded.compat.automation;

import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FarmerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfuserTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
import com.mysticalagricultureexpanded.lib.sides.MachineSlots;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Map;

/** The slots of Mystical Automation's machines for {@code SidedMachines}. Only loaded when Mystical Automation is installed. */
public final class AutomationSidedMachines {
    /** The Crafter and Altarnators: a 3 by 3 recipe grid, which often has the same item in several slots. */
    private static final MachineSlots NINE_INPUTS = MachineSlots.builder(11).inputs(0, 8).fuel(9).output(10).spreadInputs().build();

    public static final Map<Class<? extends BlockEntity>, MachineSlots> SLOTS = Map.of(
            FarmerTileEntity.class, MachineSlots.builder(16).inputs(0, 2).fuel(3).outputs(4, 12).build(),
            FertilizerTileEntity.class, MachineSlots.builder(9).inputs(0, 7).fuel(8).build(),
            // Slot 0 is the infusion crystal
            InfuserTileEntity.class, MachineSlots.builder(9).inputs(0, 6).fuel(7).output(8).build(),
            EnchanternatorTileEntity.class, MachineSlots.builder(5).inputs(0, 2).fuel(3).output(4).spreadInputs().build(),
            CrafterTileEntity.class, NINE_INPUTS,
            InfusionAltarnatorTileEntity.class, NINE_INPUTS,
            AwakeningAltarnatorTileEntity.class, NINE_INPUTS
    );

    private AutomationSidedMachines() { }
}
