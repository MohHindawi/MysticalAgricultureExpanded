package com.mysticalagricultureexpanded.feature.machine.network;

import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.gametest.Expect;
import com.mysticalagricultureexpanded.gametest.ModGameTest;
import com.mysticalagricultureexpanded.gametest.TestPlayers;
import com.mysticalagricultureexpanded.gametest.UpgradeTests;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSides;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideConfig;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaMachines;
import com.mysticalagricultureexpanded.feature.machine.workingarea.WorkingAreaWatchers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;
import java.util.Set;

/**
 * What the server does with the payloads a client sends from a machine's screen, and what it sends back: a player
 * with the machine's menu open sends each payload, and the payloads sent to them are read off their connection.
 */
public final class NetworkTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);
    private static final BlockPos OTHER_MACHINE = MACHINE.east(2);
    private static final BlockPos PLAYER = MACHINE.south(2);
    private static final SideConfig CHANGED = SideConfig.DEFAULT.withMode(RelativeSide.LEFT, SideMode.NONE)
            .withMode(RelativeSide.TOP, SideMode.OUTPUT).withAutoInput(true).withAutoOutput(true);

    private NetworkTests() { }

    @ModGameTest
    public static void loggingInSendsTheMachineSettings(GameTestHelper helper) {
        var player = TestPlayers.at(helper, PLAYER);
        var settings = TestPlayers.received(player).stream().filter(MachineSettingsPayload.class::isInstance).toList();
        Expect.equal(helper, settings, List.of(MachineSettingsPayload.current()), "machine settings sent on login");
        done(helper, player);
    }

    @ModGameTest(config = { "Machines.autoTransfer=false", "Machines.defaultRedstoneMode=IGNORE" })
    public static void theMachineSettingsFollowTheConfig(GameTestHelper helper) {
        Expect.equal(helper, MachineSettingsPayload.current(), new MachineSettingsPayload(true, RedstoneMode.IGNORE, true, true, false),
                "machine settings with autoTransfer off and IGNORE as the default mode");
        helper.succeed();
    }

    @ModGameTest
    public static void sideConfigFromTheMachinesMenuIsApplied(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendSides(helper, player, MACHINE, CHANGED);
        Expect.equal(helper, MachineSides.config(furnace), CHANGED, "side configuration");
        done(helper, player);
    }

    @ModGameTest
    public static void sideConfigNeedsTheMachinesMenu(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = TestPlayers.at(helper, PLAYER);
        sendSides(helper, player, MACHINE, CHANGED);
        Expect.equal(helper, MachineSides.config(furnace), SideConfig.DEFAULT, "side configuration sent without the menu open");
        done(helper, player);
    }

    @ModGameTest
    public static void sideConfigForAnotherMachineIsIgnored(GameTestHelper helper) {
        machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var other = machine(helper, OTHER_MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendSides(helper, player, OTHER_MACHINE, CHANGED);
        Expect.equal(helper, MachineSides.config(other), SideConfig.DEFAULT, "side configuration of a machine whose menu isn't open");
        done(helper, player);
    }

    @ModGameTest
    public static void sideConfigFromTooFarIsIgnored(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        player.teleportTo(player.getX() + 20, player.getY(), player.getZ());
        sendSides(helper, player, MACHINE, CHANGED);
        Expect.equal(helper, MachineSides.config(furnace), SideConfig.DEFAULT, "side configuration sent from 20 blocks away");
        done(helper, player);
    }

    @ModGameTest
    public static void sideModesAMachineCantUseAreDropped(GameTestHelper helper) {
        // The Harvester has no input slots
        var harvester = machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = playerUsing(helper, MACHINE);
        sendSides(helper, player, MACHINE, SideConfig.DEFAULT.withMode(RelativeSide.LEFT, SideMode.INPUT).withMode(RelativeSide.RIGHT, SideMode.OUTPUT));
        Expect.equal(helper, MachineSides.config(harvester), SideConfig.DEFAULT.withMode(RelativeSide.RIGHT, SideMode.OUTPUT),
                "side configuration of a Harvester sent an input side");
        done(helper, player);
    }

    @ModGameTest(config = "Machines.sideConfiguration=false")
    public static void sideConfigIsIgnoredWhenOff(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendSides(helper, player, MACHINE, CHANGED);
        Expect.equal(helper, MachineSides.config(furnace), SideConfig.DEFAULT, "side configuration with sideConfiguration off");
        done(helper, player);
    }

    @ModGameTest(config = "Machines.autoTransfer=false")
    public static void autoTransferIsKeptWhenOff(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendSides(helper, player, MACHINE, CHANGED);
        Expect.equal(helper, MachineSides.config(furnace), CHANGED.withAutoInput(false).withAutoOutput(false),
                "side configuration with autoTransfer off");
        done(helper, player);
    }

    @ModGameTest
    public static void redstoneModeFromTheMachinesMenuIsApplied(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendRedstone(helper, player, MACHINE, RedstoneMode.PULSE);
        Expect.equal(helper, furnace.getData(MachineAttachments.REDSTONE_MODE), RedstoneMode.PULSE, "redstone mode");
        done(helper, player);
    }

    @ModGameTest
    public static void redstoneModeNeedsTheMachinesMenu(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = TestPlayers.at(helper, PLAYER);
        sendRedstone(helper, player, MACHINE, RedstoneMode.PULSE);
        helper.assertFalse(furnace.hasData(MachineAttachments.REDSTONE_MODE), "a redstone mode sent without the menu open was set");
        done(helper, player);
    }

    @ModGameTest
    public static void redstoneModeForAnotherMachineIsIgnored(GameTestHelper helper) {
        machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var other = machine(helper, OTHER_MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendRedstone(helper, player, OTHER_MACHINE, RedstoneMode.PULSE);
        helper.assertFalse(other.hasData(MachineAttachments.REDSTONE_MODE), "the redstone mode of a machine whose menu isn't open was set");
        done(helper, player);
    }

    @ModGameTest(config = "Machines.fullRedstoneControl=false")
    public static void redstoneModeIsIgnoredWithoutFullControl(GameTestHelper helper) {
        var furnace = machine(helper, MACHINE, ModBlocks.FURNACE.get());
        var player = playerUsing(helper, MACHINE);
        sendRedstone(helper, player, MACHINE, RedstoneMode.PULSE);
        helper.assertFalse(furnace.hasData(MachineAttachments.REDSTONE_MODE), "a redstone mode was set without full redstone control");
        done(helper, player);
    }

    @ModGameTest
    public static void watchingAMachineSendsItsWorkingArea(GameTestHelper helper) {
        var harvester = machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = watching(helper, MACHINE);
        helper.runAtTickTime(2, () -> {
            Expect.equal(helper, areas(player), List.of(WorkingAreaPayload.show(harvester.getBlockPos(), WorkingAreaMachines.of(harvester))),
                    "working areas sent");
            ((IUpgradeableMachine) harvester).applyUpgrade(UpgradeTests.upgrade(MachineUpgradeTier.INFERIUM));
        });
        helper.runAtTickTime(4, () -> {
            Expect.equal(helper, areas(player), List.of(WorkingAreaPayload.show(harvester.getBlockPos(), WorkingAreaMachines.of(harvester))),
                    "working areas sent after an upgrade grew it");
        });
        helper.runAtTickTime(6, () -> {
            Expect.equal(helper, areas(player), List.of(), "working areas sent when nothing changed");
            done(helper, player);
        });
    }

    @ModGameTest
    public static void aRemovedMachineStopsItsWorkingArea(GameTestHelper helper) {
        var harvester = machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = watching(helper, MACHINE);
        helper.runAtTickTime(2, () -> {
            TestPlayers.received(player);
            helper.setBlock(MACHINE, Blocks.AIR);
        });
        helper.runAtTickTime(4, () -> {
            Expect.equal(helper, areas(player), List.of(WorkingAreaPayload.stop(harvester.getBlockPos())), "working areas sent after the machine went");
            done(helper, player);
        });
    }

    @ModGameTest
    public static void unwatchingStopsTheUpdates(GameTestHelper helper) {
        var harvester = machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = watching(helper, MACHINE);
        helper.runAtTickTime(2, () -> {
            TestPlayers.received(player);
            WatchWorkingAreaPayload.handleServer(new WatchWorkingAreaPayload(harvester.getBlockPos(), false), TestPlayers.context(player));
            ((IUpgradeableMachine) harvester).applyUpgrade(UpgradeTests.upgrade(MachineUpgradeTier.INFERIUM));
        });
        helper.runAtTickTime(4, () -> {
            Expect.equal(helper, areas(player), List.of(), "working areas sent after unwatching");
            done(helper, player);
        });
    }

    @ModGameTest
    public static void machinesWithoutAWorkingAreaCantBeWatched(GameTestHelper helper) {
        machine(helper, MACHINE, ModBlocks.FURNACE.get());
        expectNoAreas(helper, watching(helper, MACHINE));
    }

    @ModGameTest
    public static void watchingNeedsTheMachinesMenu(GameTestHelper helper) {
        machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = TestPlayers.at(helper, PLAYER);
        WatchWorkingAreaPayload.handleServer(new WatchWorkingAreaPayload(helper.absolutePos(MACHINE), true), TestPlayers.context(player));
        expectNoAreas(helper, player);
    }

    @ModGameTest(config = "Machines.showWorkingArea=false")
    public static void workingAreasAreNotSentWhenOff(GameTestHelper helper) {
        machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        expectNoAreas(helper, watching(helper, MACHINE));
    }

    @ModGameTest
    public static void leavingTheDimensionStopsTheWorkingAreas(GameTestHelper helper) {
        var harvester = machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = watching(helper, MACHINE);
        helper.runAtTickTime(2, () -> {
            TestPlayers.received(player);
            toTheNether(helper, player);
        });
        helper.runAtTickTime(4, () -> {
            Expect.equal(helper, areas(player), List.of(WorkingAreaPayload.stop(harvester.getBlockPos())), "working areas sent after leaving");
            done(helper, player);
        });
    }

    @ModGameTest
    public static void watchingInAnotherDimensionStopsTheOldAreas(GameTestHelper helper) {
        var harvester = machine(helper, MACHINE, ModBlocks.HARVESTER.get());
        var player = watching(helper, MACHINE);
        // Before the next tick sees that the player left
        toTheNether(helper, player);
        var nether = BlockPos.containing(player.position());
        WorkingAreaWatchers.watch(player, nether);
        Expect.equal(helper, areas(player), List.of(WorkingAreaPayload.stop(harvester.getBlockPos())), "working areas sent on watching in the Nether");
        WorkingAreaWatchers.unwatch(player, nether);
        done(helper, player);
    }

    @ModGameTest
    public static void aMachineInAnUnloadedChunkStaysWatched(GameTestHelper helper) {
        var player = playerUsing(helper, MACHINE);
        var far = helper.absolutePos(MACHINE).offset(1_000_000, 0, 0);
        WorkingAreaWatchers.watch(player, far);
        helper.runAtTickTime(3, () -> {
            Expect.equal(helper, areas(player), List.of(), "working areas sent for a machine in an unloaded chunk");
            WorkingAreaWatchers.unwatch(player, far);
            done(helper, player);
        });
    }

    private static void toTheNether(GameTestHelper helper, ServerPlayer player) {
        var nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        player.teleportTo(nether, 0.5, 64, 0.5, Set.of(), 0, 0, true);
    }

    private static BlockEntity machine(GameTestHelper helper, BlockPos pos, Block block) {
        helper.setBlock(pos, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
        return helper.getBlockEntity(pos, BlockEntity.class);
    }

    private static ServerPlayer playerUsing(GameTestHelper helper, BlockPos machine) {
        var player = TestPlayers.at(helper, PLAYER);
        TestPlayers.openMenu(helper, player, machine);
        TestPlayers.received(player);
        return player;
    }

    /** A player with the machine's menu open who asked to see its working area. */
    private static ServerPlayer watching(GameTestHelper helper, BlockPos machine) {
        var player = playerUsing(helper, machine);
        WatchWorkingAreaPayload.handleServer(new WatchWorkingAreaPayload(helper.absolutePos(machine), true), TestPlayers.context(player));
        return player;
    }

    private static void sendSides(GameTestHelper helper, ServerPlayer player, BlockPos machine, SideConfig config) {
        SetSideConfigPayload.handleServer(new SetSideConfigPayload(helper.absolutePos(machine), config), TestPlayers.context(player));
    }

    private static void sendRedstone(GameTestHelper helper, ServerPlayer player, BlockPos machine, RedstoneMode mode) {
        SetRedstoneModePayload.handleServer(new SetRedstoneModePayload(helper.absolutePos(machine), mode), TestPlayers.context(player));
    }

    private static List<CustomPacketPayload> areas(ServerPlayer player) {
        return TestPlayers.received(player).stream().filter(WorkingAreaPayload.class::isInstance).toList();
    }

    private static void expectNoAreas(GameTestHelper helper, ServerPlayer player) {
        helper.runAtTickTime(3, () -> {
            Expect.equal(helper, areas(player), List.of(), "working areas sent");
            done(helper, player);
        });
    }

    private static void done(GameTestHelper helper, ServerPlayer player) {
        TestPlayers.remove(player);
        helper.succeed();
    }
}
