package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.cucumber.energy.CEnergyStorage;
import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.init.ModItems;
import com.blakebr0.mysticalagriculture.item.MachineUpgradeItem;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.HarvesterTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.OreInfuserTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SoulExtractorTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.SouliumSpawnerTileEntity;
import com.mysticalagricultureexpanded.feature.machine.upgrade.UpgradeProfiles;
import com.mysticalagricultureexpanded.feature.machine.mixin.HarvesterTileEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;

/**
 * Runs machines with each upgrade (and none) and checks that they take as many ticks and as much energy per operation,
 * and hold as much energy, as the upgrade tooltips say.
 */
public final class UpgradeTests {
    private static final int INPUT = 0;
    private static final int ENERGY = 60_000;
    /** Operations to watch: the first one starts part-way, so the time between the next ones is measured. */
    private static final int OPERATIONS = 3;
    /** Input for one more operation than watched, so the fastest machines stop soon after. */
    private static final int RUNS = OPERATIONS + 1;

    private UpgradeTests() { }

    @ModGameTest(maxTicks = 700)
    public static void essenceFurnaceMatchesItsTooltips(GameTestHelper helper) {
        // Raw iron takes 200 ticks, the time the tooltips assume for the Essence Furnace
        measure(helper, ModBlocks.FURNACE.get(), tile -> set(tile, INPUT, new ItemStack(Items.RAW_IRON, RUNS)),
                tile -> ((EssenceFurnaceTileEntity) tile).getEnergy());
    }

    @ModGameTest(maxTicks = 700)
    public static void reprocessorMatchesItsTooltips(GameTestHelper helper) {
        measure(helper, ModBlocks.REPROCESSOR.get(), tile -> set(tile, INPUT, new ItemStack(item("mysticalagriculture:inferium_seeds"), RUNS)),
                tile -> ((ReprocessorTileEntity) tile).getEnergy());
    }

    @ModGameTest(maxTicks = 400)
    public static void soulExtractorMatchesItsTooltips(GameTestHelper helper) {
        measure(helper, ModBlocks.SOUL_EXTRACTOR.get(), tile -> {
            set(tile, INPUT, new ItemStack(Items.ARROW, RUNS));
            set(tile, 2, new ItemStack(ModItems.SOUL_JAR.get()));
        }, tile -> ((SoulExtractorTileEntity) tile).getEnergy());
    }

    @ModGameTest(maxTicks = 700)
    public static void oreInfuserMatchesItsTooltips(GameTestHelper helper) {
        measure(helper, ModBlocks.ORE_INFUSER.get(), tile -> {
            set(tile, INPUT, new ItemStack(Items.STONE, RUNS));
            set(tile, 1, new ItemStack(item("mysticalagriculture:coal_essence"), 3 * RUNS));
        }, tile -> ((OreInfuserTileEntity) tile).getEnergy());
    }

    @ModGameTest(maxTicks = 700)
    public static void souliumSpawnerMatchesItsTooltips(GameTestHelper helper) {
        // Its chickens would soon get in the way of the next ones, and a spawn that fails starts the operation over
        helper.onEachTick(() -> helper.killAllEntitiesOfClass(Chicken.class));
        measure(helper, ModBlocks.SOULIUM_SPAWNER.get(), tile -> set(tile, INPUT, new ItemStack(item("mysticalagriculture:chicken_essence"), 12 * RUNS)),
                tile -> ((SouliumSpawnerTileEntity) tile).getEnergy());
    }

    @ModGameTest(maxTicks = 400, alone = true)
    public static void harvesterMatchesItsTooltipsWithLowTiers(GameTestHelper helper) {
        measureHarvesters(helper, Arrays.asList(MachineUpgradeTier.TERTIUM, MachineUpgradeTier.PRUDENTIUM, MachineUpgradeTier.INFERIUM, null));
    }

    @ModGameTest(maxTicks = 400, alone = true)
    public static void harvesterMatchesItsTooltipsWithHighTiers(GameTestHelper helper) {
        measureHarvesters(helper, List.of(MachineUpgradeTier.AWAKENED_SUPREMIUM, MachineUpgradeTier.SUPREMIUM, MachineUpgradeTier.IMPERIUM));
    }

    /** One machine per tier (and none), in a row, watched until each has done {@link #OPERATIONS} with its input. */
    private static void measure(GameTestHelper helper, Block block, Consumer<BaseInventoryTileEntity> fill,
                                Function<BaseInventoryTileEntity, CEnergyStorage> energyOf) {
        var tiers = new ArrayList<@Nullable MachineUpgradeTier>();
        tiers.add(null);
        tiers.addAll(List.of(MachineUpgradeTier.values()));

        var runs = new ArrayList<Run>();
        for (int i = 0; i < tiers.size(); i++) {
            var tile = place(helper, new BlockPos(i, 1, 0), block, Direction.NORTH);
            var tier = tiers.get(i);
            if (tier != null)
                ((IUpgradeableMachine) tile).applyUpgrade(upgrade(tier));
            fill.accept(tile);
            energyOf.apply(tile).set(ENERGY);
            // An operation takes one input
            runs.add(new Run(tile, tier, energyOf.apply(tile), machine -> -get(machine, INPUT).getCount()));
        }

        watch(helper, runs);
    }

    /**
     * One Harvester per tier, each in its own row facing north with ripe wheat on the first blocks it checks, watched
     * until it has checked {@link #OPERATIONS} of them. It harvests every check, so each costs its fuel usage. The
     * fastest go first: a Harvester only reaches the rows of those before it, after they are done.
     */
    private static void measureHarvesters(GameTestHelper helper, List<@Nullable MachineUpgradeTier> tiers) {
        var runs = new ArrayList<Run>();
        for (int i = 0; i < tiers.size(); i++) {
            var tier = tiers.get(i);
            int range = HarvesterTileEntity.BASE_RANGE + (tier == null ? 0 : tier.getAddedRange());
            // It checks its area row by row from the corner left of the block in front: x - range, z - 1 first
            var pos = new BlockPos(range, 1, 2 * i + 1);
            for (int x = 0; x < OPERATIONS; x++) {
                var crop = new BlockPos(x, 1, pos.getZ() - 1);
                helper.setBlock(crop.below(), Blocks.FARMLAND);
                helper.setBlock(crop, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
            }

            var tile = (HarvesterTileEntity) place(helper, pos, ModBlocks.HARVESTER.get(), Direction.NORTH);
            if (tier != null)
                tile.applyUpgrade(upgrade(tier));
            tile.getEnergy().set(ENERGY);
            runs.add(new Run(tile, tier, tile.getEnergy(), machine -> ((HarvesterTileEntityAccessor) machine).mysticalagricultureexpanded$getLastScanIndex()));
        }

        watch(helper, runs);
    }

    private static void watch(GameTestHelper helper, List<Run> runs) {
        helper.onEachTick(() -> runs.forEach(run -> run.tick(helper)));
        helper.succeedWhen(() -> {
            for (var run : runs)
                run.check(helper);
            // Stopped, so a Harvester doesn't reach into the tests placed next to this one after it
            for (var run : runs)
                run.energy.set(0);
        });
    }

    public static MachineUpgradeItem upgrade(MachineUpgradeTier tier) {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof MachineUpgradeItem upgrade && upgrade.getTier() == tier)
                .map(MachineUpgradeItem.class::cast)
                .findFirst().orElseThrow();
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
    }

    /** One machine being watched. */
    private static final class Run {
        private final BaseInventoryTileEntity tile;
        private final @Nullable MachineUpgradeTier tier;
        private final CEnergyStorage energy;
        /** Changes once per operation. */
        private final ToIntFunction<BaseInventoryTileEntity> operations;
        private final ArrayList<Long> ticks = new ArrayList<>();
        private final ArrayList<Integer> energies = new ArrayList<>();
        private int last;

        Run(BaseInventoryTileEntity tile, @Nullable MachineUpgradeTier tier, CEnergyStorage energy, ToIntFunction<BaseInventoryTileEntity> operations) {
            this.tile = tile;
            this.tier = tier;
            this.energy = energy;
            this.operations = operations;
            this.last = operations.applyAsInt(tile);
        }

        void tick(GameTestHelper helper) {
            var now = this.operations.applyAsInt(this.tile);
            if (now != this.last && this.ticks.size() < OPERATIONS) {
                this.ticks.add(helper.getTick());
                this.energies.add(this.energy.getAmountAsInt());
            }
            this.last = now;
        }

        void check(GameTestHelper helper) {
            var name = this.tile.getBlockState().getBlock().getName().getString() + " with " + (this.tier == null ? "no upgrade" : this.tier);
            var profile = UpgradeProfiles.of(this.tile);
            helper.assertTrue(profile != null, name + " has no upgrade profile");
            Expect.equal(helper, this.energy.getCapacityAsInt(), profile.fuelCapacity(this.tier), name + ": energy capacity");
            Expect.equal(helper, this.ticks.size(), OPERATIONS, name + ": operations done");

            for (int i = 1; i < OPERATIONS; i++) {
                Expect.equal(helper, this.ticks.get(i) - this.ticks.get(i - 1), (long) profile.ticks(this.tier), name + ": ticks per operation");
                Expect.equal(helper, (long) this.energies.get(i - 1) - this.energies.get(i), profile.energy(this.tier), name + ": energy per operation");
            }
        }
    }
}
