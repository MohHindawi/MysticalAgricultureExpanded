package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.cucumber.inventory.CItemStacksHandler;
import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.blakebr0.mysticalautomation.init.ModBlocks;
import com.mysticalagricultureexpanded.lib.sides.RelativeSide;
import com.mysticalagricultureexpanded.lib.sides.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Arrays;
import java.util.List;

import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.handler;
import static com.mysticalagricultureexpanded.gametest.Machines.insert;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;
import static com.mysticalagricultureexpanded.gametest.Machines.setSide;

/**
 * Items going into Mystical Automation's recipe-grid machines are spread over the input slots that take them, so a
 * recipe with the same item in several slots doesn't wait for whole stacks. The grids here have iron in slots 0 to 3
 * and gold in slot 4.
 */
public final class SpreadInputTests {
    private static final BlockPos MACHINE = new BlockPos(3, 2, 3);
    private static final int FUEL = 9;

    private SpreadInputTests() { }

    @ModGameTest
    public static void pipeSpreadsOverTheSlotsThatTakeIt(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 10)), 10, "iron put in");
        expectInputs(helper, altarnator, 3, 3, 2, 2, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void eachSlotTheCallerAsksForSpreadsToo(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        var top = handler(helper, MACHINE, Direction.UP);
        try (var transaction = Transaction.openRoot()) {
            Expect.equal(helper, top.insert(3, ItemResource.of(Items.IRON_INGOT), 4, transaction), 4, "iron put into slot 3");
            transaction.commit();
        }
        expectInputs(helper, altarnator, 1, 1, 1, 1, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void emptiestSlotsFillFirst(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        set(altarnator, 0, new ItemStack(Items.IRON_INGOT, 5));
        set(altarnator, 2, new ItemStack(Items.IRON_INGOT, 1));
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 4));
        expectInputs(helper, altarnator, 5, 2, 2, 1, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void fullSlotsAreSkipped(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        set(altarnator, 1, new ItemStack(Items.IRON_INGOT, 64));
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 6));
        expectInputs(helper, altarnator, 2, 64, 2, 2, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void onlyTheSlotsWhoseRecipeItemMatchesTakeIt(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.GOLD_INGOT, 3));
        expectInputs(helper, altarnator, 0, 0, 0, 0, 3);
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.DIRT, 1)), 0, "dirt put in");
        helper.succeed();
    }

    @ModGameTest
    public static void fuelStillGoesInTheFront(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.NORTH), new ItemStack(Items.COAL, 5)), 5, "coal put in");
        Expect.equal(helper, get(altarnator, FUEL).getCount(), 5, "coal in the fuel slot");
        expectInputs(helper, altarnator, 0, 0, 0, 0, 0);
        helper.succeed();
    }

    @ModGameTest(maxTicks = 120)
    public static void hopperSpreads(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        helper.setBlock(MACHINE.above(), Blocks.HOPPER);
        insert(handler(helper, MACHINE.above(), null), new ItemStack(Items.IRON_INGOT, 8));
        helper.succeedWhen(() -> expectInputs(helper, altarnator, 2, 2, 2, 2, 0));
    }

    @ModGameTest(maxTicks = 60)
    public static void autoInputSpreads(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        setSide(altarnator, RelativeSide.BACK, SideMode.INPUT, true, false);
        // Behind a machine facing north is south
        helper.setBlock(MACHINE.south(), Blocks.CHEST);
        insert(handler(helper, MACHINE.south(), null), new ItemStack(Items.IRON_INGOT, 8));
        helper.succeedWhen(() -> expectInputs(helper, altarnator, 2, 2, 2, 2, 0));
    }

    @ModGameTest
    public static void configuredInputSideSpreads(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        setSide(altarnator, RelativeSide.BACK, SideMode.INPUT);
        insert(handler(helper, MACHINE, Direction.SOUTH), new ItemStack(Items.IRON_INGOT, 8));
        expectInputs(helper, altarnator, 2, 2, 2, 2, 0);
        helper.succeed();
    }

    @ModGameTest(config = "Machines.sideConfiguration=false")
    public static void spreadsWithoutSideConfiguration(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 8));
        expectInputs(helper, altarnator, 2, 2, 2, 2, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void crafterSpreads(GameTestHelper helper) {
        var crafter = withGrid(place(helper, MACHINE, ModBlocks.CRAFTER.get(), Direction.NORTH));
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 8));
        expectInputs(helper, crafter, 2, 2, 2, 2, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void awakeningAltarnatorSpreads(GameTestHelper helper) {
        var altarnator = withGrid(place(helper, MACHINE, ModBlocks.AWAKENING_ALTARNATOR.get(), Direction.NORTH));
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 8));
        expectInputs(helper, altarnator, 2, 2, 2, 2, 0);
        helper.succeed();
    }

    @ModGameTest
    public static void enchanternatorSpreads(GameTestHelper helper) {
        var enchanternator = place(helper, MACHINE, ModBlocks.ENCHANTERNATOR.get(), Direction.NORTH);
        grid(enchanternator, List.of(Items.IRON_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT));
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 6));
        Expect.equal(helper, List.of(get(enchanternator, 0).getCount(), get(enchanternator, 1).getCount(), get(enchanternator, 2).getCount()),
                List.of(3, 3, 0), "items in slots 0 to 2");
        helper.succeed();
    }

    @ModGameTest(config = "Machines.spreadInputs=false")
    public static void fillsTheFirstSlotWithTheSpreadingOff(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 8));
        expectInputs(helper, altarnator, 8, 0, 0, 0, 0);
        helper.succeed();
    }

    @ModGameTest(config = "Machines.enabled=false")
    public static void fillsTheFirstSlotWithTheMachineChangesOff(GameTestHelper helper) {
        var altarnator = altarnator(helper);
        insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.IRON_INGOT, 8));
        expectInputs(helper, altarnator, 8, 0, 0, 0, 0);
        helper.succeed();
    }

    /** An Infusion Altarnator facing north, iron in its recipe grid's slots 0 to 3 and gold in slot 4. */
    private static BaseInventoryTileEntity altarnator(GameTestHelper helper) {
        return withGrid(place(helper, MACHINE, ModBlocks.INFUSION_ALTARNATOR.get(), Direction.NORTH));
    }

    private static BaseInventoryTileEntity withGrid(BaseInventoryTileEntity machine) {
        grid(machine, List.of(Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT));
        return machine;
    }

    /** Sets the items of the machine's recipe grid, the ghost items that say what each input slot takes. */
    private static void grid(BaseInventoryTileEntity machine, List<Item> items) {
        try {
            var field = machine.getClass().getDeclaredField("recipeInventory");
            field.setAccessible(true);
            var grid = (CItemStacksHandler) field.get(machine);
            for (int i = 0; i < items.size(); i++)
                grid.set(i, ItemResource.of(items.get(i)), 1);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** How many items the input slots 0 to 4 hold. */
    private static void expectInputs(GameTestHelper helper, BaseInventoryTileEntity machine, int... counts) {
        var actual = new int[counts.length];
        Arrays.setAll(actual, slot -> get(machine, slot).getCount());
        Expect.equal(helper, Arrays.toString(actual), Arrays.toString(counts), "items in input slots 0 to " + (counts.length - 1));
    }
}
