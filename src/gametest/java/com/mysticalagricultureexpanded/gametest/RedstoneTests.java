package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;

import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;

/** Redstone control, on an Essence Furnace with energy and something to smelt. */
public final class RedstoneTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);
    private static final BlockPos POWER = MACHINE.east();
    private static final int INPUT = 0;
    private static final int OUTPUT = 2;
    private static final int CHECK_TICK = 30;

    private RedstoneTests() { }

    @ModGameTest
    public static void pausesWhenPoweredByDefault(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        helper.setBlock(POWER, Blocks.REDSTONE_BLOCK);
        expectWorking(helper, furnace, false, "a powered machine with the default mode");
    }

    @ModGameTest
    public static void worksUnpoweredByDefault(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        expectWorking(helper, furnace, true, "an unpowered machine with the default mode");
    }

    @ModGameTest
    public static void runWhenPoweredNeedsASignal(GameTestHelper helper) {
        var unpowered = furnace(helper, null);
        MachineRedstone.setMode(unpowered, RedstoneMode.RUN_WHEN_POWERED);
        var powered = place(helper, MACHINE.north(2), ModBlocks.FURNACE.get(), Direction.NORTH);
        fill((EssenceFurnaceTileEntity) powered, null);
        MachineRedstone.setMode(powered, RedstoneMode.RUN_WHEN_POWERED);
        helper.setBlock(MACHINE.north(2).east(), Blocks.REDSTONE_BLOCK);
        helper.runAtTickTime(CHECK_TICK, () -> {
            helper.assertTrue(progress(unpowered) == 0, "an unpowered machine set to run when powered worked");
            helper.assertTrue(progress((EssenceFurnaceTileEntity) powered) > 0, "a powered machine set to run when powered didn't work");
            helper.succeed();
        });
    }

    @ModGameTest
    public static void ignoreWorksWhilePowered(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        MachineRedstone.setMode(furnace, RedstoneMode.IGNORE);
        helper.setBlock(POWER, Blocks.REDSTONE_BLOCK);
        expectWorking(helper, furnace, true, "a powered machine set to ignore redstone");
    }

    @ModGameTest
    public static void offNeverWorks(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        MachineRedstone.setMode(furnace, RedstoneMode.OFF);
        expectWorking(helper, furnace, false, "a machine set to off");
    }

    @ModGameTest(maxTicks = 60)
    public static void pulseDoesOneOperationPerPulse(GameTestHelper helper) {
        // With an Awakened Supremium upgrade an operation takes a tick, so a charge that isn't used up shows
        var furnace = furnace(helper, MachineUpgradeTier.AWAKENED_SUPREMIUM);
        helper.setBlock(POWER, Blocks.REDSTONE_BLOCK);
        // A signal that's already on when the mode is picked isn't a pulse
        MachineRedstone.setMode(furnace, RedstoneMode.PULSE);
        helper.runAtTickTime(5, () -> helper.setBlock(POWER, Blocks.AIR));
        helper.runAtTickTime(10, () -> helper.setBlock(POWER, Blocks.REDSTONE_BLOCK));
        // Another block next to it changing while the signal stays on isn't a pulse either
        helper.runAtTickTime(13, () -> helper.setBlock(MACHINE.west(), Blocks.STONE));
        helper.runAtTickTime(15, () -> helper.setBlock(POWER, Blocks.AIR));
        helper.runAtTickTime(20, () -> helper.setBlock(POWER, Blocks.REDSTONE_BLOCK));
        helper.runAtTickTime(40, () -> {
            Expect.equal(helper, get(furnace, OUTPUT).getCount(), 2, "operations after two pulses");
            helper.succeed();
        });
    }

    @ModGameTest(config = "Machines.fullRedstoneControl=false")
    public static void basicControlPausesWhenPowered(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        // The mode set under full control doesn't count under basic control
        MachineRedstone.setMode(furnace, RedstoneMode.IGNORE);
        helper.setBlock(POWER, Blocks.REDSTONE_BLOCK);
        expectWorking(helper, furnace, false, "a powered machine under basic redstone control");
    }

    @ModGameTest(config = { "Machines.fullRedstoneControl=false", "Machines.basicRedstoneControl=false" })
    public static void nativeControlIgnoresRedstone(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        helper.setBlock(POWER, Blocks.REDSTONE_BLOCK);
        expectWorking(helper, furnace, true, "a powered Essence Furnace without redstone control");
    }

    @ModGameTest(maxTicks = 80)
    public static void cachedSignalFollowsAPoweredBlock(GameTestHelper helper) {
        followsAPoweredBlock(helper);
    }

    @ModGameTest(maxTicks = 80, config = "Machines.cacheRedstoneSignal=false")
    public static void uncachedSignalFollowsAPoweredBlock(GameTestHelper helper) {
        followsAPoweredBlock(helper);
    }

    @ModGameTest(config = "Machines.defaultRedstoneMode=OFF")
    public static void untouchedMachineUsesTheConfiguredMode(GameTestHelper helper) {
        var furnace = furnace(helper, null);
        expectWorking(helper, furnace, false, "a machine nobody set a mode for, with the default mode off,");
    }

    @ModGameTest(config = "Machines.defaultRedstoneMode=PULSE")
    public static void untouchedMachineInPulseModeWaitsForAPulse(GameTestHelper helper) {
        var pulsed = furnace(helper, null);
        var waiting = place(helper, MACHINE.north(2), ModBlocks.FURNACE.get(), Direction.NORTH);
        fill((EssenceFurnaceTileEntity) waiting, null);
        helper.runAtTickTime(5, () -> helper.setBlock(POWER, Blocks.REDSTONE_BLOCK));
        helper.runAtTickTime(CHECK_TICK, () -> {
            helper.assertTrue(progress(pulsed) > 0, "a pulsed machine didn't work");
            Expect.equal(helper, progress((EssenceFurnaceTileEntity) waiting), 0, "progress of a machine that got no pulse");
            helper.assertTrue(MachineRedstone.isPaused(helper.getLevel(), helper.absolutePos(MACHINE.above()), false), "a pulse machine that isn't there can work");
            helper.succeed();
        });
    }

    private static void followsAPoweredBlock(GameTestHelper helper) {
        // A lever powers the stone it's on, and the stone powers the machine: the machine is two blocks from the change
        var furnace = furnace(helper, null);
        var stone = MACHINE.south();
        var lever = stone.south();
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING, Direction.SOUTH));
        helper.runAtTickTime(10, () -> {
            helper.assertTrue(progress(furnace) > 0, "the machine didn't start");
            helper.pullLever(lever);
        });
        var paused = new int[1];
        helper.runAtTickTime(12, () -> paused[0] = progress(furnace));
        helper.runAtTickTime(30, () -> {
            Expect.equal(helper, progress(furnace), paused[0], "progress of a machine powered through a block");
            helper.pullLever(lever);
        });
        helper.runAtTickTime(50, () -> {
            helper.assertTrue(progress(furnace) > paused[0], "the machine didn't go on when the lever went off");
            helper.succeed();
        });
    }

    private static EssenceFurnaceTileEntity furnace(GameTestHelper helper, MachineUpgradeTier tier) {
        var furnace = (EssenceFurnaceTileEntity) place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        fill(furnace, tier);
        return furnace;
    }

    private static void fill(EssenceFurnaceTileEntity furnace, MachineUpgradeTier tier) {
        if (tier != null)
            ((IUpgradeableMachine) furnace).applyUpgrade(UpgradeTests.upgrade(tier));
        set(furnace, INPUT, new ItemStack(Items.RAW_IRON, 64));
        furnace.getEnergy().set(60_000);
    }

    private static int progress(EssenceFurnaceTileEntity furnace) {
        return furnace.getProgress() + 200 * get(furnace, OUTPUT).getCount();
    }

    private static void expectWorking(GameTestHelper helper, EssenceFurnaceTileEntity furnace, boolean working, String what) {
        helper.runAtTickTime(CHECK_TICK, () -> {
            helper.assertTrue(progress(furnace) > 0 == working, what + (working ? " didn't work" : " worked"));
            helper.succeed();
        });
    }
}
