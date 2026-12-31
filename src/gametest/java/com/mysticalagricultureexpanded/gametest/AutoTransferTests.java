package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.blakebr0.mysticalagriculture.block.EssenceFurnaceBlock;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.mysticalagricultureexpanded.gametest.Machines.count;
import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.handler;
import static com.mysticalagricultureexpanded.gametest.Machines.insert;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;
import static com.mysticalagricultureexpanded.gametest.Machines.setSide;

/** How much auto-transfer moves, and when it moves nothing, on Essence Furnaces (input 0, fuel 1, output 2). */
public final class AutoTransferTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int OUTPUT = 2;
    /** Long enough for a few moves at the default interval of 20 ticks. */
    private static final int WAIT = 70;

    private AutoTransferTests() { }

    @ModGameTest
    public static void movesTheConfiguredAmountsWithoutAnUpgrade(GameTestHelper helper) {
        firstMoves(helper, null, 16, 16, 32);
    }

    @ModGameTest
    public static void movesMoreWithAnUpgrade(GameTestHelper helper) {
        // Inferium: 1.2 times as fast (200 to 166 ticks), so 16 and 32 become 20 and 39; it burns fuel twice as fast, so 32
        firstMoves(helper, MachineUpgradeTier.INFERIUM, 20, 32, 39);
    }

    @ModGameTest(config = "Machines.autoTransferScalesWithUpgrades=false")
    public static void movesTheConfiguredAmountsWithAnUpgradeWhenNotScaled(GameTestHelper helper) {
        firstMoves(helper, MachineUpgradeTier.INFERIUM, 16, 16, 32);
    }

    @ModGameTest(config = { "Machines.autoInputItems=5", "Machines.autoOutputItems=7" })
    public static void movesTheAmountsSetInTheConfig(GameTestHelper helper) {
        firstMoves(helper, null, 5, 5, 7);
    }

    /**
     * A furnace pulling raw iron from a chest behind it and coal from one on its left, and pushing iron ingots into one
     * above it: checks how many items each chest gains or loses in the first move. The furnace has no energy, so it
     * neither smelts nor burns what it gets... until it burns a coal, which is why the chests are counted, not its slots.
     */
    private static void firstMoves(GameTestHelper helper, @Nullable MachineUpgradeTier tier, int inputs, int fuel, int outputs) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        if (tier != null)
            ((IUpgradeableMachine) furnace).applyUpgrade(UpgradeTests.upgrade(tier));
        set(furnace, OUTPUT, new ItemStack(Items.IRON_INGOT, 64));
        setSide(furnace, RelativeSide.BACK, SideMode.INPUT, true, true);
        setSide(furnace, RelativeSide.LEFT, SideMode.FUEL, true, true);
        setSide(furnace, RelativeSide.TOP, SideMode.OUTPUT, true, true);

        // Behind a furnace facing north is south, its left is east
        var inputChest = chest(helper, MACHINE.south(), Items.RAW_IRON);
        var fuelChest = chest(helper, MACHINE.east(), Items.COAL);
        var outputChest = MACHINE.above();
        helper.setBlock(outputChest, Blocks.CHEST);

        var moved = new FirstMove(helper, inputChest, Items.RAW_IRON, 128);
        var burned = new FirstMove(helper, fuelChest, Items.COAL, 128);
        var pushed = new FirstMove(helper, outputChest, Items.IRON_INGOT, 0);
        helper.succeedWhen(() -> {
            Expect.equal(helper, moved.amount(), inputs, "raw iron pulled in the first move");
            Expect.equal(helper, burned.amount(), fuel, "coal pulled in the first move");
            Expect.equal(helper, pushed.amount(), outputs, "iron ingots pushed in the first move");
        });
    }

    @ModGameTest(maxTicks = WAIT + 10)
    public static void fullMachinePullsNothing(GameTestHelper helper) {
        var furnace = (EssenceFurnaceTileEntity) place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        // Dirt doesn't smelt, so the furnace stays full of energy and burns no coal
        set(furnace, INPUT, new ItemStack(Items.DIRT, 64));
        set(furnace, FUEL, new ItemStack(Items.COAL, 64));
        furnace.getEnergy().set(furnace.getEnergy().getCapacityAsInt());
        setSide(furnace, RelativeSide.BACK, SideMode.INPUT, true, false);
        setSide(furnace, RelativeSide.LEFT, SideMode.FUEL, true, false);
        var inputChest = chest(helper, MACHINE.south(), Items.DIRT);
        var fuelChest = chest(helper, MACHINE.east(), Items.COAL);

        helper.runAtTickTime(WAIT, () -> {
            Expect.equal(helper, count(helper, inputChest, Items.DIRT), 128, "dirt pulled into a full input slot");
            Expect.equal(helper, count(helper, fuelChest, Items.COAL), 128, "coal pulled into a full fuel slot");
            helper.succeed();
        });
    }

    @ModGameTest
    public static void machinePullsFromAMachineThatDoesNotPush(GameTestHelper helper) {
        var from = from(helper, MACHINE, SideMode.OUTPUT, false);
        var into = into(helper, MACHINE.south(), SideMode.INPUT, true);
        helper.succeedWhen(() -> {
            Expect.equal(helper, get(into, INPUT).getCount(), 10, "raw iron pulled from the other machine");
            Expect.equal(helper, get(from, OUTPUT).getCount(), 0, "raw iron left in the other machine");
        });
    }

    @ModGameTest
    public static void machinePushesIntoAMachine(GameTestHelper helper) {
        var from = from(helper, MACHINE, SideMode.OUTPUT, true);
        var into = into(helper, MACHINE.south(), SideMode.INPUT, false);
        helper.succeedWhen(() -> {
            Expect.equal(helper, get(into, INPUT).getCount(), 10, "raw iron pushed into the other machine");
            Expect.equal(helper, get(from, OUTPUT).getCount(), 0, "raw iron left in the machine");
        });
    }

    @ModGameTest
    public static void machinesBothMovingLeaveItToTheOnePushing(GameTestHelper helper) {
        var from = from(helper, MACHINE, SideMode.OUTPUT, true);
        set(from, OUTPUT, new ItemStack(Items.RAW_IRON, 64));
        var into = into(helper, MACHINE.south(), SideMode.INPUT, true);
        // 32 at a time, as it pushes; pulling too would add 16 at a time in between
        var counts = new ArrayList<Integer>();
        helper.onEachTick(() -> {
            var count = get(into, INPUT).getCount();
            if (count != (counts.isEmpty() ? 0 : counts.getLast()))
                counts.add(count);
        });
        helper.succeedWhen(() -> {
            Expect.equal(helper, get(from, OUTPUT).getCount(), 0, "raw iron left in the machine");
            Expect.equal(helper, counts, List.of(32, 64), "raw iron in the other machine after each move");
        });
    }

    @ModGameTest(maxTicks = WAIT + 10)
    public static void machinesMoveNothingBetweenSidesThatDoNotFit(GameTestHelper helper) {
        // Pulling from a side that only takes items in
        var pulledFrom = from(helper, MACHINE, SideMode.INPUT, false);
        var puller = into(helper, MACHINE.south(), SideMode.INPUT, true);
        // Pushing into a side that only gives items out
        var pusher = from(helper, MACHINE.east(2), SideMode.OUTPUT, true);
        var pushedInto = into(helper, MACHINE.east(2).south(), SideMode.OUTPUT, false);

        helper.runAtTickTime(WAIT, () -> {
            Expect.equal(helper, get(pulledFrom, OUTPUT).getCount(), 10, "raw iron pulled through an input side");
            Expect.equal(helper, get(puller, INPUT).getCount(), 0, "raw iron in the machine pulling");
            Expect.equal(helper, get(pusher, OUTPUT).getCount(), 10, "raw iron pushed into an output side");
            Expect.equal(helper, get(pushedInto, INPUT).getCount(), 0, "raw iron in the machine pushed into");
            helper.succeed();
        });
    }

    @ModGameTest
    public static void turningAMachineTellsThePipesOnIt(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.BACK, SideMode.NONE);
        // A pipe north of the machine, on its front
        var changes = new AtomicInteger();
        var pipe = BlockCapabilityCache.create(Capabilities.Item.BLOCK, helper.getLevel(), helper.absolutePos(MACHINE), Direction.NORTH,
                () -> true, changes::incrementAndGet);
        helper.assertTrue(pipe.getCapability() != null, "the front has no handler");

        helper.runAfterDelay(2, () -> {
            changes.set(0);
            // Facing south, the machine's back (no handler) is north, where the pipe is
            var turned = helper.getBlockState(MACHINE).setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH);
            helper.getLevel().setBlock(helper.absolutePos(MACHINE), turned, 3);
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(changes.get() > 0, "the pipe wasn't told the machine turned");
            helper.assertTrue(pipe.getCapability() == null, "the pipe still has a handler on the machine's back");
        });
    }

    @ModGameTest
    public static void lightingUpLeavesThePipesOnAMachineAlone(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.BACK, SideMode.NONE);
        var changes = new AtomicInteger();
        BlockCapabilityCache.create(Capabilities.Item.BLOCK, helper.getLevel(), helper.absolutePos(MACHINE), Direction.NORTH,
                () -> true, changes::incrementAndGet).getCapability();

        helper.runAfterDelay(2, () -> {
            changes.set(0);
            var running = helper.getBlockState(MACHINE).setValue(EssenceFurnaceBlock.RUNNING, true);
            helper.getLevel().setBlock(helper.absolutePos(MACHINE), running, 3);
        });
        helper.runAfterDelay(4, () -> {
            helper.assertTrue(changes.get() == 0, "the pipe was told to look again " + changes.get() + " times, yet nothing changed for it");
            helper.succeed();
        });
    }

    /** A furnace facing north with 10 raw iron in its output slot, its back set to {@code mode}. */
    private static EssenceFurnaceTileEntity from(GameTestHelper helper, BlockPos pos, SideMode mode, boolean autoOutput) {
        var furnace = (EssenceFurnaceTileEntity) place(helper, pos, ModBlocks.FURNACE.get(), Direction.NORTH);
        set(furnace, OUTPUT, new ItemStack(Items.RAW_IRON, 10));
        setSide(furnace, RelativeSide.BACK, mode, false, autoOutput);
        return furnace;
    }

    /** A furnace facing north, south of the one {@link #from} placed, its front (facing that one's back) set to {@code mode}. */
    private static EssenceFurnaceTileEntity into(GameTestHelper helper, BlockPos pos, SideMode mode, boolean autoInput) {
        var furnace = (EssenceFurnaceTileEntity) place(helper, pos, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.FRONT, mode, autoInput, false);
        return furnace;
    }

    /** A chest with two stacks of {@code item}. */
    private static BlockPos chest(GameTestHelper helper, BlockPos pos, Item item) {
        helper.setBlock(pos, Blocks.CHEST);
        insert(handler(helper, pos, null), new ItemStack(item, 64));
        insert(handler(helper, pos, null), new ItemStack(item, 64));
        return pos;
    }

    /** How many of an item a chest gained or lost the first time its count changed. */
    private static final class FirstMove {
        private int amount;

        FirstMove(GameTestHelper helper, BlockPos chest, Item item, int start) {
            helper.onEachTick(() -> {
                if (this.amount == 0)
                    this.amount = Math.abs(count(helper, chest, item) - start);
            });
        }

        int amount() {
            return this.amount;
        }
    }
}
