package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalautomation.tileentity.FertilizerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingArea;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaMachines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.Optional;

import static com.mysticalagricultureexpanded.gametest.Machines.place;

/** The working area each machine shows, read off the machine in the world. */
public final class WorkingAreaTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);

    private WorkingAreaTests() { }

    @ModGameTest
    public static void souliumSpawnerSpawnsAroundItself(GameTestHelper helper) {
        var spawner = place(helper, MACHINE, ModBlocks.SOULIUM_SPAWNER.get(), Direction.NORTH);
        var pos = spawner.getBlockPos();

        Expect.equal(helper, WorkingAreaMachines.of(spawner), new WorkingArea(pos.offset(-3, 0, -3), pos.offset(3, 0, 3), Optional.empty()), "area");
        helper.assertFalse(WorkingAreaMachines.showsNext(spawner), "a spawner shows a next block");
        helper.succeed();
    }

    @ModGameTest
    public static void fertilizerWorksOnTheSquareInFrontOfIt(GameTestHelper helper) {
        var fertilizer = (FertilizerTileEntity) place(helper, MACHINE, com.blakebr0.mysticalautomation.init.ModBlocks.FERTILIZER.get(), Direction.EAST);
        var center = fertilizer.getBlockPos().east(2);

        // Before its first operation it starts at the corner on its front's left
        Expect.equal(helper, WorkingAreaMachines.of(fertilizer),
                new WorkingArea(center.offset(-1, 0, -1), center.offset(1, 0, 1), Optional.of(center.offset(-1, 0, -1))), "area");
        helper.assertTrue(WorkingAreaMachines.showsNext(fertilizer), "the fertilizer shows no next block");

        ((IUpgradeableMachine) fertilizer).applyUpgrade(UpgradeTests.upgrade(MachineUpgradeTier.INFERIUM));
        var range = 1 + MachineUpgradeTier.INFERIUM.getAddedRange();
        var grown = fertilizer.getBlockPos().east(range + 1);
        Expect.equal(helper, WorkingAreaMachines.of(fertilizer),
                new WorkingArea(grown.offset(-range, 0, -range), grown.offset(range, 0, range), Optional.of(grown.offset(-range, 0, -range))),
                "area with an Inferium upgrade");
        helper.succeed();
    }
}
