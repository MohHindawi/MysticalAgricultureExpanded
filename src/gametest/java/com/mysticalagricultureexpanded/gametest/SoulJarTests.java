package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.api.util.MobSoulUtils;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.lib.ModMobSoulTypes;
import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.mysticalagricultureexpanded.feature.machine.sides.RelativeSide;
import com.mysticalagricultureexpanded.feature.machine.sides.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import static com.mysticalagricultureexpanded.gametest.Machines.count;
import static com.mysticalagricultureexpanded.gametest.Machines.extract;
import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.handler;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;
import static com.mysticalagricultureexpanded.gametest.Machines.setSide;

/**
 * The Soul Extractor's jar slot (2) only gives full jars to pipes, hoppers and its own auto-output; a jar that isn't
 * full only comes out by a player taking it.
 */
public final class SoulJarTests {
    private static final BlockPos MACHINE = new BlockPos(3, 2, 3);
    private static final int JAR = 2;
    /** The jar slot in the machine's menu, after the upgrade slot. */
    private static final int JAR_MENU_SLOT = 3;

    private SoulJarTests() { }

    @ModGameTest(maxTicks = 80)
    public static void jarThatIsNotFullStaysInTheMachine(GameTestHelper helper) {
        var extractor = outputEverywhere(helper);
        set(extractor, JAR, partlyFilled());

        expectNoPipeTakesTheJar(helper);
        helper.runAtTickTime(60, () -> {
            expectJarStayed(helper, extractor);
            helper.succeed();
        });
    }

    @ModGameTest(maxTicks = 80)
    public static void emptyJarStaysInTheMachine(GameTestHelper helper) {
        var extractor = outputEverywhere(helper);
        set(extractor, JAR, new ItemStack(ModItems.SOUL_JAR.get()));

        expectNoPipeTakesTheJar(helper);
        helper.runAtTickTime(60, () -> {
            expectJarStayed(helper, extractor);
            helper.succeed();
        });
    }

    @ModGameTest(maxTicks = 80, config = "Machines.sideConfiguration=false")
    public static void jarThatIsNotFullStaysInTheMachineWithoutSideConfiguration(GameTestHelper helper) {
        var extractor = place(helper, MACHINE, ModBlocks.SOUL_EXTRACTOR.get(), Direction.NORTH);
        helper.setBlock(MACHINE.below(), Blocks.HOPPER);
        set(extractor, JAR, partlyFilled());

        expectNoPipeTakesTheJar(helper);
        helper.runAtTickTime(60, () -> {
            expectJarStayed(helper, extractor);
            helper.succeed();
        });
    }

    @ModGameTest
    public static void fullJarIsPushedOut(GameTestHelper helper) {
        var extractor = outputEverywhere(helper);
        set(extractor, JAR, MobSoulUtils.getFilledSoulJar(ModMobSoulTypes.PIG, ModItems.SOUL_JAR.get()));

        helper.succeedWhen(() -> helper.assertTrue(get(extractor, JAR).isEmpty(), "the full jar stayed in the machine"));
    }

    @ModGameTest
    public static void playerTakesAJarThatIsNotFull(GameTestHelper helper) {
        var extractor = place(helper, MACHINE, ModBlocks.SOUL_EXTRACTOR.get(), Direction.NORTH);
        set(extractor, JAR, partlyFilled());
        var player = TestPlayers.at(helper, MACHINE.north());
        TestPlayers.openMenu(helper, player, MACHINE);
        var menu = player.containerMenu;

        helper.assertTrue(menu.getSlot(JAR_MENU_SLOT).mayPickup(player), "the player can't pick the jar up");
        menu.quickMoveStack(player, JAR_MENU_SLOT);

        helper.assertTrue(get(extractor, JAR).isEmpty(), "shift-clicking left the jar in the machine");
        Expect.equal(helper, player.getInventory().countItem(ModItems.SOUL_JAR.get()), 1, "jars in the player's inventory");
        helper.succeed();
    }

    /** A Soul Extractor with every side an auto-pushing output, a chest on top and a hopper under it. */
    private static BaseInventoryTileEntity outputEverywhere(GameTestHelper helper) {
        var extractor = place(helper, MACHINE, ModBlocks.SOUL_EXTRACTOR.get(), Direction.NORTH);
        for (var side : RelativeSide.values())
            setSide(extractor, side, SideMode.OUTPUT, false, true);
        helper.setBlock(MACHINE.above(), Blocks.CHEST);
        helper.setBlock(MACHINE.below(), Blocks.HOPPER);
        return extractor;
    }

    private static void expectNoPipeTakesTheJar(GameTestHelper helper) {
        for (var direction : Direction.values())
            Expect.equal(helper, extract(handler(helper, MACHINE, direction), JAR, 1), 0, "jar taken from the " + direction + " side");
        Expect.equal(helper, extract(handler(helper, MACHINE, null), JAR, 1), 0, "jar taken without a side");
    }

    private static void expectJarStayed(GameTestHelper helper, BaseInventoryTileEntity extractor) {
        Expect.equal(helper, get(extractor, JAR).getCount(), 1, "jars in the machine");
        if (helper.getBlockState(MACHINE.above()).is(Blocks.CHEST))
            Expect.equal(helper, count(helper, MACHINE.above(), ModItems.SOUL_JAR.get()), 0, "jars pushed into the chest");
        Expect.equal(helper, count(helper, MACHINE.below(), ModItems.SOUL_JAR.get()), 0, "jars pulled by the hopper");
    }

    private static ItemStack partlyFilled() {
        return MobSoulUtils.getSoulJar(ModMobSoulTypes.PIG, 3, ModItems.SOUL_JAR.get());
    }
}
