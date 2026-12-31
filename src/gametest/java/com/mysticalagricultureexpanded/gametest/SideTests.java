package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;

import static com.mysticalagricultureexpanded.gametest.Machines.count;
import static com.mysticalagricultureexpanded.gametest.Machines.extract;
import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.handler;
import static com.mysticalagricultureexpanded.gametest.Machines.insert;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;
import static com.mysticalagricultureexpanded.gametest.Machines.setSide;

/** Side configuration and auto-transfer, on an Essence Furnace (input 0, fuel 1, output 2). */
public final class SideTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);
    private static final int INPUT = 0;
    private static final int FUEL = 1;
    private static final int OUTPUT = 2;

    private SideTests() { }

    @ModGameTest
    public static void askingWithoutASideSeesTheWholeMachine(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        for (var side : RelativeSide.values())
            setSide(furnace, side, SideMode.NONE);
        set(furnace, INPUT, new ItemStack(Items.RAW_IRON, 2));
        set(furnace, OUTPUT, new ItemStack(Items.IRON_INGOT, 3));
        Expect.equal(helper, count(helper, MACHINE, Items.RAW_IRON), 2, "raw iron seen without a side");
        Expect.equal(helper, count(helper, MACHINE, Items.IRON_INGOT), 3, "iron ingots seen without a side");
        helper.succeed();
    }

    @ModGameTest
    public static void defaultSidesWorkAsBefore(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.RAW_IRON, 4)), 4, "raw iron in from the top");
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.NORTH), new ItemStack(Items.COAL, 2)), 2, "coal in from the front");
        Expect.equal(helper, get(furnace, INPUT).getCount(), 4, "input slot");
        Expect.equal(helper, get(furnace, FUEL).getCount(), 2, "fuel slot");
        helper.succeed();
    }

    @ModGameTest
    public static void noneSideHasNoHandler(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.TOP, SideMode.NONE);
        helper.assertTrue(handler(helper, MACHINE, Direction.UP) == null, "a None side gives pipes a handler");
        helper.assertTrue(handler(helper, MACHINE, Direction.NORTH) != null, "the other sides lost their handler");
        helper.succeed();
    }

    @ModGameTest
    public static void inputSideTakesInputsOnly(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.BACK, SideMode.INPUT);
        var back = handler(helper, MACHINE, Direction.SOUTH);
        Expect.equal(helper, insert(back, new ItemStack(Items.COAL)), 0, "coal in through an input side");
        Expect.equal(helper, insert(back, new ItemStack(Items.STICK)), 0, "something that doesn't smelt in through an input side");
        Expect.equal(helper, insert(back, new ItemStack(Items.RAW_IRON, 3)), 3, "raw iron in through an input side");
        Expect.equal(helper, get(furnace, INPUT).getCount(), 3, "input slot");
        set(furnace, OUTPUT, new ItemStack(Items.IRON_INGOT, 5));
        Expect.equal(helper, extract(back, OUTPUT, 5), 0, "output out through an input side");
        helper.succeed();
    }

    @ModGameTest
    public static void fuelSideTakesFuelOnly(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.BOTTOM, SideMode.FUEL);
        var bottom = handler(helper, MACHINE, Direction.DOWN);
        Expect.equal(helper, insert(bottom, new ItemStack(Items.RAW_IRON)), 0, "raw iron in through a fuel side");
        Expect.equal(helper, insert(bottom, new ItemStack(Items.COAL, 7)), 7, "coal in through a fuel side");
        Expect.equal(helper, get(furnace, FUEL).getCount(), 7, "fuel slot");
        helper.succeed();
    }

    @ModGameTest
    public static void outputSideGivesOutputsAndEmptyBuckets(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.LEFT, SideMode.OUTPUT);
        var left = handler(helper, MACHINE, Direction.EAST);
        set(furnace, INPUT, new ItemStack(Items.RAW_IRON, 2));
        set(furnace, OUTPUT, new ItemStack(Items.IRON_INGOT, 5));
        set(furnace, FUEL, new ItemStack(Items.BUCKET));
        Expect.equal(helper, insert(left, new ItemStack(Items.RAW_IRON)), 0, "raw iron in through an output side");
        Expect.equal(helper, extract(left, INPUT, 2), 0, "input out through an output side");
        Expect.equal(helper, extract(left, OUTPUT, 5), 5, "output out through an output side");
        Expect.equal(helper, extract(left, FUEL, 1), 1, "empty bucket out through an output side");
        set(furnace, FUEL, new ItemStack(Items.COAL, 3));
        Expect.equal(helper, extract(left, FUEL, 3), 0, "fuel out through an output side");
        helper.succeed();
    }

    @ModGameTest
    public static void sidesTurnWithTheMachine(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.EAST);
        setSide(furnace, RelativeSide.LEFT, SideMode.NONE);
        // Left of a machine facing east, seen from in front of it, is south
        helper.assertTrue(handler(helper, MACHINE, Direction.SOUTH) == null, "the left side of a machine facing east isn't south");
        helper.assertTrue(handler(helper, MACHINE, Direction.NORTH) != null, "the right side of a machine facing east has no handler");

        place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.WEST);
        helper.assertTrue(handler(helper, MACHINE, Direction.NORTH) == null, "the left side didn't turn with the machine");
        helper.assertTrue(handler(helper, MACHINE, Direction.SOUTH) != null, "the old left side still has no handler");
        helper.succeed();
    }

    @ModGameTest
    public static void autoInputPullsFromAChest(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        var chest = MACHINE.south();
        helper.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        insert(handler(helper, chest, null), new ItemStack(Items.RAW_IRON, 10));
        insert(handler(helper, chest, null), new ItemStack(Items.COAL, 10));
        setSide(furnace, RelativeSide.BACK, SideMode.INPUT, true, false);
        helper.succeedWhen(() -> {
            Expect.equal(helper, count(helper, chest, Items.RAW_IRON), 0, "raw iron left in the chest");
            Expect.equal(helper, count(helper, chest, Items.COAL), 10, "coal left in the chest");
        });
    }

    @ModGameTest
    public static void autoOutputPushesIntoAChest(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        var chest = MACHINE.above();
        helper.setBlock(chest, Blocks.CHEST);
        set(furnace, OUTPUT, new ItemStack(Items.IRON_INGOT, 20));
        set(furnace, INPUT, new ItemStack(Items.STONE, 1));
        setSide(furnace, RelativeSide.TOP, SideMode.OUTPUT, false, true);
        helper.succeedWhen(() -> {
            Expect.equal(helper, count(helper, chest, Items.IRON_INGOT), 20, "iron ingots in the chest");
            Expect.equal(helper, count(helper, chest, Items.STONE), 0, "inputs pushed into the chest");
        });
    }

    @ModGameTest(maxTicks = 80, config = "Machines.autoTransfer=false")
    public static void autoTransferOffMovesNothing(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        var chest = MACHINE.above();
        helper.setBlock(chest, Blocks.CHEST);
        set(furnace, OUTPUT, new ItemStack(Items.IRON_INGOT, 20));
        setSide(furnace, RelativeSide.TOP, SideMode.OUTPUT, false, true);
        helper.runAtTickTime(60, () -> {
            Expect.equal(helper, count(helper, chest, Items.IRON_INGOT), 0, "iron ingots pushed with auto-transfer off");
            helper.succeed();
        });
    }
}
