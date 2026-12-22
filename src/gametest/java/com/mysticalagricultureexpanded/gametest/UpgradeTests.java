package com.mysticalagricultureexpanded.gametest;

import com.blakebr0.cucumber.energy.CEnergyStorage;
import com.blakebr0.cucumber.tileentity.BaseInventoryTileEntity;
import com.blakebr0.mysticalagriculture.api.machine.IUpgradeableMachine;
import com.blakebr0.mysticalagriculture.api.machine.MachineUpgradeTier;
import com.blakebr0.mysticalagriculture.init.ModBlocks;
import com.blakebr0.mysticalagriculture.item.MachineUpgradeItem;
import com.blakebr0.mysticalagriculture.tileentity.EssenceFurnaceTileEntity;
import com.blakebr0.mysticalagriculture.tileentity.ReprocessorTileEntity;
import com.mysticalagricultureexpanded.lib.upgrade.UpgradeProfiles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Function;

import static com.mysticalagricultureexpanded.gametest.Machines.get;
import static com.mysticalagricultureexpanded.gametest.Machines.place;
import static com.mysticalagricultureexpanded.gametest.Machines.set;

/**
 * Runs machines with each upgrade (and none) and checks that they take as many ticks and as much energy per operation,
 * and hold as much energy, as the upgrade tooltips say.
 */
public final class UpgradeTests {
    private static final int INPUT = 0;
    private static final int OUTPUT = 2;
    private static final int ENERGY = 60_000;
    /** Operations to watch: the first one starts part-way, so the time between the next ones is measured. */
    private static final int OPERATIONS = 3;

    private UpgradeTests() { }

    @ModGameTest(maxTicks = 700)
    public static void essenceFurnaceMatchesItsTooltips(GameTestHelper helper) {
        // Raw iron takes 200 ticks, the time the tooltips assume for the Essence Furnace
        measure(helper, ModBlocks.FURNACE.get(), new ItemStack(Items.RAW_IRON, 16), tile -> ((EssenceFurnaceTileEntity) tile).getEnergy());
    }

    @ModGameTest(maxTicks = 700)
    public static void reprocessorMatchesItsTooltips(GameTestHelper helper) {
        var seeds = BuiltInRegistries.ITEM.getValue(Identifier.parse("mysticalagriculture:inferium_seeds"));
        measure(helper, ModBlocks.REPROCESSOR.get(), new ItemStack(seeds, 16), tile -> ((ReprocessorTileEntity) tile).getEnergy());
    }

    private static void measure(GameTestHelper helper, Block block, ItemStack input, Function<BaseInventoryTileEntity, CEnergyStorage> energyOf) {
        var runs = new ArrayList<Run>();
        var tiers = new ArrayList<@Nullable MachineUpgradeTier>();
        tiers.add(null);
        tiers.addAll(java.util.List.of(MachineUpgradeTier.values()));

        for (int i = 0; i < tiers.size(); i++) {
            var tile = place(helper, new BlockPos(i, 1, 0), block, Direction.NORTH);
            var tier = tiers.get(i);
            if (tier != null)
                ((IUpgradeableMachine) tile).applyUpgrade(upgrade(tier));
            set(tile, INPUT, input.copy());
            energyOf.apply(tile).set(ENERGY);
            runs.add(new Run(tile, tier, energyOf.apply(tile)));
        }

        helper.onEachTick(() -> runs.forEach(run -> run.tick(helper)));
        helper.succeedWhen(() -> {
            for (var run : runs)
                run.check(helper);
        });
    }

    private static MachineUpgradeItem upgrade(MachineUpgradeTier tier) {
        return BuiltInRegistries.ITEM.stream()
                .filter(item -> item instanceof MachineUpgradeItem upgrade && upgrade.getTier() == tier)
                .map(MachineUpgradeItem.class::cast)
                .findFirst().orElseThrow();
    }

    /** One machine being watched. */
    private static final class Run {
        private final BaseInventoryTileEntity tile;
        private final @Nullable MachineUpgradeTier tier;
        private final CEnergyStorage energy;
        private final ArrayList<Long> ticks = new ArrayList<>();
        private final ArrayList<Integer> energies = new ArrayList<>();
        private int outputs;

        Run(BaseInventoryTileEntity tile, @Nullable MachineUpgradeTier tier, CEnergyStorage energy) {
            this.tile = tile;
            this.tier = tier;
            this.energy = energy;
        }

        void tick(GameTestHelper helper) {
            var count = get(this.tile, OUTPUT).getCount();
            if (count > this.outputs && this.ticks.size() < OPERATIONS) {
                this.ticks.add(helper.getTick());
                this.energies.add(this.energy.getAmountAsInt());
            }
            this.outputs = count;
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
