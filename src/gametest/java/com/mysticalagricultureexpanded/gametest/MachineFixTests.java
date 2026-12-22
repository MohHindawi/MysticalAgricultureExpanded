package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.cucumber.tileentity.BaseTileEntity;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.mysticalagricultureexpanded.lib.MachineClientSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;

/** The fixes and savings on MA's machines: the Harvester's item duplication, and client updates nothing reads. */
public final class MachineFixTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);

    private MachineFixTests() { }

    @ModGameTest
    public static void harvesterKeepsSplitDrops(GameTestHelper helper) {
        Expect.equal(helper, harvestTenWheat(helper), 70, "wheat after harvesting 10 into a slot with room for 4");
        helper.succeed();
    }

    @ModGameTest(config = "Machines.fixHarvesterItemDuplication=false")
    public static void harvesterDuplicatesWithoutTheFix(GameTestHelper helper) {
        // MA's own behavior: the 4 that fit are made again in the next slot
        Expect.equal(helper, harvestTenWheat(helper), 74, "wheat after harvesting 10 into a slot with room for 4, without the fix");
        helper.succeed();
    }

    @ModGameTest
    public static void machinesSkipUnreadClientUpdates(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        var altar = helper.getBlockEntity(placeBlock(helper, MACHINE.east(2), ModBlocks.INFUSION_ALTAR.get()), BaseTileEntity.class);
        helper.assertFalse(MachineClientSync.shouldDispatch(furnace), "the Essence Furnace sends client updates nothing reads");
        helper.assertTrue(MachineClientSync.shouldDispatch(altar), "the Infusion Altar doesn't send its client updates");

        furnace.setChangedFast();
        furnace.dispatchIfChanged();
        helper.assertTrue(isChanged(furnace), "the Essence Furnace's update went out");
        helper.succeed();
    }

    @ModGameTest(config = "Machines.skipUnusedClientSync=false")
    public static void machinesSendClientUpdatesWithoutTheSaving(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        helper.assertTrue(MachineClientSync.shouldDispatch(furnace), "the Essence Furnace skips client updates with the saving off");
        furnace.setChangedFast();
        furnace.dispatchIfChanged();
        helper.assertFalse(isChanged(furnace), "the Essence Furnace's update didn't go out");
        helper.succeed();
    }

    @ModGameTest
    public static void souliumSpawnerSendsRecipeChangesOnly(GameTestHelper helper) {
        var spawner = place(helper, MACHINE, ModBlocks.SOULIUM_SPAWNER.get(), Direction.NORTH);
        // The first check after loading sends once, then nothing until the recipe changes
        MachineClientSync.shouldDispatch(spawner);
        helper.assertFalse(MachineClientSync.shouldDispatch(spawner), "the Soulium Spawner sends updates without a recipe change");
        helper.succeed();
    }

    /** Harvests 10 wheat into a Harvester with 60 wheat in its first output slot, and gives how many it has then. */
    private static int harvestTenWheat(GameTestHelper helper) {
        var harvester = (HarvesterTileEntity) place(helper, MACHINE, ModBlocks.HARVESTER.get(), Direction.NORTH);
        set(harvester, 1, new ItemStack(Items.WHEAT, 60));
        try {
            Method add = HarvesterTileEntity.class.getDeclaredMethod("addItemToInventory", ItemStack.class, Level.class, BlockPos.class);
            add.setAccessible(true);
            add.invoke(harvester, new ItemStack(Items.WHEAT, 10), helper.getLevel(), helper.absolutePos(MACHINE.north()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }

        var total = 0;
        for (int i = 1; i < harvester.getInventory().size(); i++)
            total += get(harvester, i).getCount();
        return total;
    }

    private static BlockPos placeBlock(GameTestHelper helper, BlockPos pos, net.minecraft.world.level.block.Block block) {
        helper.setBlock(pos, block);
        return pos;
    }

    private static boolean isChanged(BaseTileEntity tile) {
        try {
            Field field = BaseTileEntity.class.getDeclaredField("isChanged");
            field.setAccessible(true);
            return field.getBoolean(tile);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
