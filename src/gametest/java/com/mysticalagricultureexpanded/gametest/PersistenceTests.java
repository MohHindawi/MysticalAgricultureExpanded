package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.mysticalagricultureexpanded.feature.machine.MachineAttachments;
import com.mysticalagricultureexpanded.feature.machine.redstone.MachineRedstone;
import com.mysticalagricultureexpanded.feature.machine.redstone.PulseState;
import com.mysticalagricultureexpanded.config.RedstoneMode;
import com.mysticalagricultureexpanded.feature.machine.sides.MachineSides;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideConfig;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.attachment.AttachmentHolder;

import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.handler;
import static com.mysticalagricultureexpanded.gametest.Machines.insert;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;
import static com.mysticalagricultureexpanded.gametest.Machines.setSide;

/**
 * What a machine keeps when its chunk is saved and loaded again (the world reloading, or the chunk unloading), and
 * what it loses when it's broken and placed again. On an Essence Furnace facing north, so its top is up.
 */
public final class PersistenceTests {
    private static final BlockPos MACHINE = new BlockPos(3, 1, 3);
    private static final int INPUT = 0;

    private PersistenceTests() { }

    @ModGameTest
    public static void machineKeepsItsSettingsWhenLoadedAgain(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        MachineRedstone.setMode(furnace, RedstoneMode.PULSE);
        furnace.setData(MachineAttachments.PULSE_STATE, new PulseState(true, true));
        setSide(furnace, RelativeSide.TOP, SideMode.NONE, true, false);
        var config = MachineSides.config(furnace);

        var loaded = reload(helper, furnace);

        Expect.equal(helper, loaded.getExistingDataOrNull(MachineAttachments.REDSTONE_MODE), RedstoneMode.PULSE, "redstone mode");
        Expect.equal(helper, loaded.getExistingDataOrNull(MachineAttachments.PULSE_STATE), new PulseState(true, true), "pulse charge");
        Expect.equal(helper, MachineSides.config(loaded), config, "side configuration");
        helper.succeed();
    }

    @ModGameTest
    public static void loadedMachineGivesPipesItsSides(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        setSide(furnace, RelativeSide.TOP, SideMode.NONE);
        setSide(furnace, RelativeSide.BOTTOM, SideMode.INPUT);
        // Asked once before the reload, so the old machine's handlers are made and would be used if they were kept
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.RAW_IRON)), 0, "raw iron in from the top before");

        helper.getLevel().setBlockEntity(reload(helper, furnace));

        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.RAW_IRON)), 0, "raw iron in from the top");
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.DOWN), new ItemStack(Items.RAW_IRON, 3)), 3, "raw iron in from the bottom");
        var now = helper.getBlockEntity(MACHINE, EssenceFurnaceTileEntity.class);
        Expect.equal(helper, get(now, INPUT).getCount(), 3, "input slot of the loaded machine");
        helper.succeed();
    }

    @ModGameTest
    public static void untouchedMachineSavesNothingOfOurs(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        // Set back to the default: a machine whose sides were changed back saves as one nobody changed
        setSide(furnace, RelativeSide.TOP, SideMode.NONE);
        MachineSides.setConfig(furnace, SideConfig.DEFAULT);

        var tag = save(helper, furnace);

        helper.assertFalse(tag.contains(AttachmentHolder.ATTACHMENTS_NBT_KEY), "saved attachments: " + tag.get(AttachmentHolder.ATTACHMENTS_NBT_KEY));
        helper.succeed();
    }

    @ModGameTest
    public static void brokenMachineStartsOverWhenPlacedAgain(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        MachineRedstone.setMode(furnace, RedstoneMode.OFF);
        setSide(furnace, RelativeSide.TOP, SideMode.NONE, true, true);
        handler(helper, MACHINE, Direction.UP);

        helper.destroyBlock(MACHINE);
        helper.assertBlockPresent(Blocks.AIR, MACHINE);
        var placed = (EssenceFurnaceTileEntity) place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);

        helper.assertTrue(placed.getExistingDataOrNull(MachineAttachments.REDSTONE_MODE) == null, "the redstone mode was kept");
        Expect.equal(helper, MachineSides.config(placed), SideConfig.DEFAULT, "side configuration");
        Expect.equal(helper, insert(handler(helper, MACHINE, Direction.UP), new ItemStack(Items.RAW_IRON, 64)), 64, "raw iron in from the top");
        placed.getEnergy().set(60_000);
        helper.runAtTickTime(20, () -> {
            helper.assertTrue(placed.getProgress() > 0, "the placed machine didn't work");
            helper.succeed();
        });
    }

    @ModGameTest
    public static void machineInPulseModeIsChargedOnlyByAPulseAfterLoading(GameTestHelper helper) {
        var furnace = place(helper, MACHINE, ModBlocks.FURNACE.get(), Direction.NORTH);
        helper.setBlock(MACHINE.east(), Blocks.REDSTONE_BLOCK);
        MachineRedstone.setMode(furnace, RedstoneMode.PULSE);

        var loaded = reload(helper, furnace);
        helper.getLevel().setBlockEntity(loaded);
        var now = helper.getBlockEntity(MACHINE, EssenceFurnaceTileEntity.class);
        set(now, INPUT, new ItemStack(Items.RAW_IRON, 64));
        now.getEnergy().set(60_000);

        // The signal was on before the reload and still is, so a block next to it changing isn't a pulse
        helper.runAtTickTime(5, () -> helper.setBlock(MACHINE.west(), Blocks.STONE));
        helper.runAtTickTime(20, () -> {
            Expect.equal(helper, now.getProgress(), 0, "progress without a pulse");
            helper.succeed();
        });
    }

    private static CompoundTag save(GameTestHelper helper, BlockEntity tile) {
        return tile.saveWithFullMetadata(helper.getLevel().registryAccess());
    }

    /** The machine as its chunk would load it again from what it saved. */
    private static BlockEntity reload(GameTestHelper helper, BlockEntity tile) {
        var loaded = BlockEntity.loadStatic(tile.getBlockPos(), tile.getBlockState(), save(helper, tile), helper.getLevel().registryAccess());
        helper.assertTrue(loaded != null, "the machine didn't load");
        return loaded;
    }
}
