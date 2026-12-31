package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.mysticalagricultureexpanded.feature.accelerator.AcceleratorBlocks;
import com.mysticalagricultureexpanded.config.ModConfigs;
import com.mysticalagricultureexpanded.feature.accelerator.AcceleratorLight;
import com.mysticalagricultureexpanded.config.DenseAcceleratorTier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.ticks.LevelChunkTicks;

/**
 * MA's Growth Accelerators with this mod's changes, and Dense Growth Accelerators, on a {@link CountingPlant}. The
 * accelerators are ticked by hand, so each test sees exactly one accelerator cycle.
 * <p>
 * The layout is a column: accelerators from {@link #BOTTOM} up to {@link #TOP}, soil above them and the plant on top.
 */
public final class AcceleratorTests {
    private static final BlockPos BOTTOM = new BlockPos(3, 1, 3);
    private static final BlockPos TOP = BOTTOM.above(2);
    private static final BlockPos SOIL = TOP.above();
    private static final BlockPos PLANT = SOIL.above();

    private AcceleratorTests() { }

    @ModGameTest
    public static void aRunGivesOneTickPerBlock(GameTestHelper helper) {
        column(helper, normal(), 3, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 3, "random ticks from a run of three");
        for (int i = 0; i < 3; i++) {
            var pos = BOTTOM.above(i);
            helper.assertTrue(isLit(helper, pos), "a block of the run in range of the plant isn't lit");
            Expect.equal(helper, helper.getBlockState(pos).getValue(AcceleratorLight.LIGHT_PHASE),
                    Mth.positiveModulo(helper.absolutePos(pos).getY(), 3), "light phase");
        }
        helper.succeed();
    }

    @ModGameTest
    public static void blocksBelowTheTopDoNothing(GameTestHelper helper) {
        column(helper, normal(), 3, 0);
        helper.tickBlock(BOTTOM);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 0, "random ticks from a block below the top of its run");
        Expect.equal(helper, scheduledIn(helper, BOTTOM), (long) ModConfigs.acceleratorSleepCheckTicks(), "ticks until it checks in again");
        helper.succeed();
    }

    @ModGameTest
    public static void aBlockPlacedBelowAnotherSleeps(GameTestHelper helper) {
        helper.setBlock(TOP, normal());
        helper.setBlock(BOTTOM.above(), normal());
        Expect.equal(helper, scheduledIn(helper, BOTTOM.above()), (long) ModConfigs.acceleratorSleepCheckTicks(), "ticks until a block placed below another checks in");
        helper.succeed();
    }

    @ModGameTest
    public static void removingTheTopWakesTheNextBlock(GameTestHelper helper) {
        helper.setBlock(TOP, normal());
        helper.setBlock(BOTTOM.above(), normal());
        helper.setBlock(TOP, Blocks.AIR);
        var delay = scheduledIn(helper, BOTTOM.above());
        helper.assertTrue(delay > 0 && delay < ModConfigs.acceleratorSleepCheckTicks(), "the new top block's next cycle is in " + delay + " ticks");
        helper.succeed();
    }

    @ModGameTest
    public static void grownPlantsGetNoTicks(GameTestHelper helper) {
        column(helper, normal(), 3, CountingPlant.MAX_AGE - 2);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 2, "random ticks to a plant two stages from grown");
        helper.succeed();
    }

    @ModGameTest(config = "GrowthAccelerators.skipGrownPlants=false")
    public static void grownPlantsGetTicksWhenAsked(GameTestHelper helper) {
        column(helper, normal(), 3, CountingPlant.MAX_AGE);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 3, "random ticks to a grown plant");
        helper.succeed();
    }

    @ModGameTest(config = "GrowthAccelerators.glowWhenActive=false")
    public static void noLightWhenGlowIsOff(GameTestHelper helper) {
        column(helper, normal(), 1, 0);
        helper.tickBlock(TOP);
        helper.assertFalse(isLit(helper, TOP), "an accelerator lit up with glowWhenActive off");
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 1, "random ticks");
        helper.succeed();
    }

    @ModGameTest
    public static void noPlantNoLight(GameTestHelper helper) {
        helper.setBlock(TOP, normal());
        helper.setBlock(TOP, lit(normal()));
        helper.tickBlock(TOP);
        helper.assertFalse(isLit(helper, TOP), "an accelerator with no plant in range is lit");
        helper.succeed();
    }

    @ModGameTest(config = "GrowthAccelerators.groupRuns=false")
    public static void ungroupedBlocksEachTickOnTheirOwn(GameTestHelper helper) {
        column(helper, normal(), 3, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 1, "random ticks from the top block on its own");
        helper.tickBlock(BOTTOM);
        helper.tickBlock(BOTTOM.above());
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 3, "random ticks after each block ran");
        helper.succeed();
    }

    @ModGameTest
    public static void theTopBlockSkipsThePlantRightOnIt(GameTestHelper helper) {
        // The blocks below the top see a plant directly on it; the top block, like MA's, only looks from 2 blocks up
        for (int i = 0; i < 3; i++)
            helper.setBlock(BOTTOM.above(i), normal());
        CountingPlant.place(helper, SOIL, 0);
        CountingPlant.place(helper, PLANT, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, SOIL), 2, "random ticks to the plant on top of the run");
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 1, "random ticks to the plant above that");
        helper.succeed();
    }

    @ModGameTest(config = { "GrowthAccelerators.enabled=false", "DenseGrowthAccelerators.overrideNormalAccelerators=false" })
    public static void changesOffRunsMasOwnTick(GameTestHelper helper) {
        column(helper, normal(), 3, CountingPlant.MAX_AGE);
        helper.setBlock(TOP, lit(normal()));
        helper.tickBlock(TOP);
        helper.assertFalse(isLit(helper, TOP), "the light stayed on with the changes off");
        // MA's tick: one random tick from the block ticked, grown or not
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 1, "random ticks from MA's tick");
        helper.tickBlock(BOTTOM);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 2, "random ticks after a lower block ran too");
        helper.succeed();
    }

    @ModGameTest(config = "GrowthAccelerators.enabled=false")
    public static void changesOffStillLeavePlantsToDenseAccelerators(GameTestHelper helper) {
        helper.setBlock(BOTTOM.above(), normal());
        helper.setBlock(TOP, dense(DenseAcceleratorTier.INFERIUM));
        helper.setBlock(SOIL, Blocks.DIRT);
        CountingPlant.place(helper, PLANT, 0);
        helper.tickBlock(BOTTOM.above());
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 0, "random ticks from a normal accelerator under a dense one");
        helper.succeed();
    }

    @ModGameTest
    public static void denseGivesNineTicks(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 1, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 9, "random ticks from a Dense Growth Accelerator");
        helper.assertTrue(isLit(helper, TOP), "a Dense Growth Accelerator in range isn't lit");
        helper.succeed();
    }

    @ModGameTest(config = "DenseGrowthAccelerators.randomTicksPerCycle=4")
    public static void denseTicksAreConfigurable(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 1, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 4, "random ticks with randomTicksPerCycle=4");
        helper.succeed();
    }

    @ModGameTest
    public static void denseRangeCountsBlocksUnderTheSoil(GameTestHelper helper) {
        // Inferium reaches 1 block under the soil: only the top of a run of three
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 3, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 9, "random ticks from a run of three Dense Inferium");
        helper.assertTrue(isLit(helper, TOP), "the block in range isn't lit");
        helper.assertFalse(isLit(helper, BOTTOM), "a block out of range is lit");
        helper.succeed();
    }

    @ModGameTest(config = "DenseGrowthAccelerators.inferium.range=3")
    public static void denseRangeIsConfigurable(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 3, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 27, "random ticks from a run of three with range 3");
        helper.assertTrue(isLit(helper, BOTTOM), "the bottom block in range isn't lit");
        helper.succeed();
    }

    @ModGameTest
    public static void aGapUnderTheSoilDoesntCount(GameTestHelper helper) {
        // Like a crux: one empty block between the soil and the accelerator doesn't use up its range
        helper.setBlock(BOTTOM.above(), dense(DenseAcceleratorTier.INFERIUM));
        helper.setBlock(SOIL, Blocks.DIRT);
        CountingPlant.place(helper, PLANT, 0);
        helper.tickBlock(BOTTOM.above());
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 9, "random ticks across a gap under the soil");
        helper.succeed();
    }

    @ModGameTest
    public static void denseTicksOnlyGrowingPlants(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 1, CountingPlant.MAX_AGE - 4);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 4, "random ticks to a plant four stages from grown");
        helper.succeed();
    }

    @ModGameTest(config = "DenseGrowthAccelerators.inferium.enabled=false")
    public static void aDisabledTierDoesNothing(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 1, 0);
        helper.setBlock(TOP, lit(dense(DenseAcceleratorTier.INFERIUM)));
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 0, "random ticks from a disabled tier");
        helper.assertFalse(isLit(helper, TOP), "a disabled tier stayed lit");
        helper.succeed();
    }

    @ModGameTest(config = "DenseGrowthAccelerators.enabled=false")
    public static void allDisabledDoesNothing(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 1, 0);
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 0, "random ticks with Dense Growth Accelerators off");
        helper.succeed();
    }

    @ModGameTest(config = "DenseGrowthAccelerators.glowWhenActive=false")
    public static void denseLightIsConfigurable(GameTestHelper helper) {
        column(helper, dense(DenseAcceleratorTier.INFERIUM), 1, 0);
        helper.tickBlock(TOP);
        helper.assertFalse(isLit(helper, TOP), "a Dense Growth Accelerator lit up with glowWhenActive off");
        helper.succeed();
    }

    @ModGameTest
    public static void normalAcceleratorsLeaveDensePlantsAlone(GameTestHelper helper) {
        helper.setBlock(BOTTOM.above(), normal());
        helper.setBlock(TOP, dense(DenseAcceleratorTier.INFERIUM));
        helper.setBlock(SOIL, Blocks.DIRT);
        CountingPlant.place(helper, PLANT, 0);
        helper.tickBlock(BOTTOM.above());
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 0, "random ticks from a normal accelerator to a dense one's plant");
        helper.succeed();
    }

    @ModGameTest(config = "DenseGrowthAccelerators.overrideNormalAccelerators=false")
    public static void bothKindsStackWithoutTheOverride(GameTestHelper helper) {
        helper.setBlock(BOTTOM.above(), normal());
        helper.setBlock(TOP, dense(DenseAcceleratorTier.INFERIUM));
        helper.setBlock(SOIL, Blocks.DIRT);
        CountingPlant.place(helper, PLANT, 0);
        helper.tickBlock(BOTTOM.above());
        helper.tickBlock(TOP);
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 10, "random ticks from a normal and a dense accelerator");
        helper.succeed();
    }

    @ModGameTest
    public static void denseBlocksBelowTheTopAreDormant(GameTestHelper helper) {
        var dense = dense(DenseAcceleratorTier.INFERIUM);
        helper.setBlock(TOP, dense);
        helper.setBlock(BOTTOM.above(), dense);
        helper.assertTrue(scheduledIn(helper, TOP) > 0, "the top Dense Growth Accelerator has no cycle scheduled");
        Expect.equal(helper, scheduledIn(helper, BOTTOM.above()), -1L, "ticks until a dormant block's next cycle (-1: none)");
        helper.setBlock(TOP, Blocks.AIR);
        helper.assertTrue(scheduledIn(helper, BOTTOM.above()) > 0, "the new top Dense Growth Accelerator has no cycle scheduled");
        helper.succeed();
    }

    @ModGameTest
    public static void aDenseBlockPlacedOnTopTakesOver(GameTestHelper helper) {
        var dense = dense(DenseAcceleratorTier.INFERIUM);
        helper.setBlock(BOTTOM.above(), dense);
        helper.setBlock(TOP, dense);
        helper.setBlock(SOIL, Blocks.DIRT);
        CountingPlant.place(helper, PLANT, 0);
        // the old top still has its cycle scheduled, but it's not the top any more
        helper.tickBlock(BOTTOM.above());
        Expect.equal(helper, CountingPlant.ticks(helper, PLANT), 0, "random ticks from a dense block that's no longer the top");
        helper.succeed();
    }

    /** {@code count} accelerators up to {@link #TOP}, the soil and a plant at {@code age}. */
    private static void column(GameTestHelper helper, Block accelerator, int count, int age) {
        for (int i = 0; i < count; i++)
            helper.setBlock(TOP.below(i), accelerator);
        helper.setBlock(SOIL, Blocks.DIRT);
        CountingPlant.place(helper, PLANT, age);
    }

    private static Block normal() {
        return ModBlocks.INFERIUM_GROWTH_ACCELERATOR.get();
    }

    private static Block dense(DenseAcceleratorTier tier) {
        return AcceleratorBlocks.DENSE_GROWTH_ACCELERATORS.get(tier).get();
    }

    private static BlockState lit(Block accelerator) {
        return accelerator.defaultBlockState().setValue(AcceleratorLight.ACTIVE, true);
    }

    private static boolean isLit(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(AcceleratorLight.ACTIVE);
    }

    /** Ticks until the scheduled tick of the block at {@code pos}, or -1 if it has none. */
    @SuppressWarnings("unchecked")
    private static long scheduledIn(GameTestHelper helper, BlockPos pos) {
        var level = helper.getLevel();
        var absolute = helper.absolutePos(pos);
        var ticks = (LevelChunkTicks<Block>) level.getChunkAt(absolute).getBlockTicks();
        return ticks.getAll()
                .filter(tick -> tick.pos().equals(absolute))
                .mapToLong(tick -> tick.triggerTick() - level.getGameTime())
                .min()
                .orElse(-1);
    }
}
