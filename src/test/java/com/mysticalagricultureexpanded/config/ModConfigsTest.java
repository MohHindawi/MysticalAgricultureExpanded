package com.mysticalagricultureexpanded.config;

import com.mysticalagricultureexpanded.lib.DenseAcceleratorTier;
import com.mysticalagricultureexpanded.lib.redstone.RedstoneControl;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.OptionalInt;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

import static com.mysticalagricultureexpanded.testing.TestConfig.with;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Each feature is on by default (detailed armor's are off until its switch is on), and off once its section's switch or
 * any option it hangs on is off.
 */
class ModConfigsTest {
    private record Feature(String name, BooleanSupplier on, List<ModConfigSpec.BooleanValue> switches) {
        @Override
        public String toString() {
            return this.name;
        }
    }

    static Stream<Arguments> features() {
        var machines = ModConfigs.MACHINE_CHANGES_ENABLED;
        var accelerators = ModConfigs.GROWTH_ACCELERATOR_CHANGES_ENABLED;
        var cans = ModConfigs.WATERING_CAN_CHANGES_ENABLED;
        return Stream.of(
                feature("dense accelerators override normal", ModConfigs::denseAcceleratorsOverrideNormal,
                        ModConfigs.DENSE_ACCELERATORS_ENABLED, ModConfigs.DENSE_ACCELERATOR_OVERRIDES_NORMAL),
                feature("group accelerator runs", ModConfigs::groupsAcceleratorRuns, accelerators, ModConfigs.GROWTH_ACCELERATOR_GROUP_RUNS),
                feature("skip grown plants", ModConfigs::acceleratorsSkipGrownPlants, accelerators, ModConfigs.GROWTH_ACCELERATOR_SKIP_GROWN_PLANTS),
                feature("accelerators glow", ModConfigs::acceleratorsGlow, accelerators, ModConfigs.GROWTH_ACCELERATOR_GLOW),
                feature("harvester duplication fix", ModConfigs::harvesterFixesDuplication, machines, ModConfigs.HARVESTER_FIX_DUPLICATION),
                feature("progress overflow fix", ModConfigs::machinesFixProgressOverflow, machines, ModConfigs.MACHINE_FIX_PROGRESS_OVERFLOW),
                feature("rearrange screens", ModConfigs::machinesRearrangeScreens, machines, ModConfigs.MACHINE_REARRANGE_SCREENS),
                feature("hide unusable Insanium slot", ModConfigs::infuserHidesUnusableInsaniumSlot,
                        machines, ModConfigs.MACHINE_REARRANGE_SCREENS, ModConfigs.MACHINE_HIDE_UNUSABLE_INSANIUM_SLOT),
                feature("skip client sync", ModConfigs::machinesSkipUnusedClientSync, machines, ModConfigs.MACHINE_SKIP_CLIENT_SYNC),
                feature("cache redstone signal", ModConfigs::machinesCacheRedstoneSignal, machines, ModConfigs.MACHINE_CACHE_REDSTONE_SIGNAL),
                feature("show working area", ModConfigs::machinesShowWorkingArea, machines, ModConfigs.MACHINE_SHOW_WORKING_AREA),
                feature("show upgrade effects", ModConfigs::machinesShowUpgradeEffects, machines, ModConfigs.MACHINE_SHOW_UPGRADE_EFFECTS),
                feature("side configuration", ModConfigs::machinesSideConfiguration, machines, ModConfigs.MACHINE_SIDE_CONFIGURATION),
                feature("auto-transfer", ModConfigs::machinesAutoTransfer,
                        machines, ModConfigs.MACHINE_SIDE_CONFIGURATION, ModConfigs.MACHINE_AUTO_TRANSFER),
                feature("Awakened Supremium color", () -> ModConfigs.awakenedSupremiumTooltipColor().isPresent(),
                        ModConfigs.AWAKENED_SUPREMIUM_ORANGE_ENABLED),
                feature("filled watering cans", ModConfigs::wateringCansShowFilled, cans, ModConfigs.WATERING_CAN_SHOW_FILLED),
                feature("watering can sparkles", ModConfigs::wateringCansShowGrowthParticles, cans, ModConfigs.WATERING_CAN_GROWTH_PARTICLES),
                feature("softer watering sound", ModConfigs::wateringCansSofterSound, cans, ModConfigs.WATERING_CAN_SOFTER_SOUND),
                feature("empty watering can message", ModConfigs::wateringCansShowEmptyMessage, cans, ModConfigs.WATERING_CAN_EMPTY_MESSAGE));
    }

    private static Arguments feature(String name, BooleanSupplier on, ModConfigSpec.BooleanValue... switches) {
        return Arguments.of(new Feature(name, on, List.of(switches)));
    }

    @ParameterizedTest
    @MethodSource("features")
    void isOnByDefault(Feature feature) {
        assertTrue(feature.on.getAsBoolean());
    }

    @ParameterizedTest
    @MethodSource("features")
    void isOffWithAnyOfItsSwitchesOff(Feature feature) {
        for (var value : feature.switches)
            with(value, false, () -> assertFalse(feature.on.getAsBoolean(), feature + " with " + value.getPath() + " off"));
    }

    static Stream<Arguments> detailedArmor() {
        var armor = ModConfigs.DETAILED_ARMOR_ENABLED;
        return Stream.of(
                feature("shoulder plates", ModConfigs::awakenedSupremiumShoulderPlates, armor, ModConfigs.DETAILED_ARMOR_SHOULDER_PLATES),
                feature("horns", ModConfigs::awakenedSupremiumHorns, armor, ModConfigs.DETAILED_ARMOR_HORNS),
                feature("ringed helmet", ModConfigs::awakenedSupremiumRingedHelmet, armor, ModConfigs.DETAILED_ARMOR_RINGED_HELMET),
                feature("chainmail chestplate", ModConfigs::awakenedSupremiumChainmailChestplate, armor, ModConfigs.DETAILED_ARMOR_CHAINMAIL_CHESTPLATE),
                feature("plated leggings", ModConfigs::awakenedSupremiumPlatedLeggings, armor, ModConfigs.DETAILED_ARMOR_PLATED_LEGGINGS),
                feature("ringed boots", ModConfigs::awakenedSupremiumRingedBoots, armor, ModConfigs.DETAILED_ARMOR_RINGED_BOOTS));
    }

    @ParameterizedTest
    @MethodSource("detailedArmor")
    void isOffByDefaultAndOnWithDetailedArmorOn(Feature feature) {
        assertFalse(ModConfigs.DETAILED_ARMOR_ENABLED.getDefault());
        assertFalse(feature.on.getAsBoolean(), "MA's armor looks as in MA by default");
        with(ModConfigs.DETAILED_ARMOR_ENABLED, true, () -> {
            assertTrue(feature.on.getAsBoolean());
            for (var value : feature.switches)
                with(value, false, () -> assertFalse(feature.on.getAsBoolean(), feature + " with " + value.getPath() + " off"));
        });
    }

    @Test
    void denseAcceleratorTierNeedsTheFeatureAndItself() {
        var tier = DenseAcceleratorTier.TERTIUM;
        assertTrue(ModConfigs.isDenseAcceleratorEnabled(tier));
        with(ModConfigs.DENSE_ACCELERATORS_ENABLED, false, () -> assertFalse(ModConfigs.isDenseAcceleratorEnabled(tier)));
        with(ModConfigs.denseAccelerator(tier).enabled(), false, () -> {
            assertFalse(ModConfigs.isDenseAcceleratorEnabled(tier));
            assertTrue(ModConfigs.isDenseAcceleratorEnabled(DenseAcceleratorTier.IMPERIUM), "the other tiers stay on");
        });
    }

    @Test
    void longestDenseRangeIsThatOfTheEnabledTiers() {
        var longest = DenseAcceleratorTier.AWAKENED_SUPREMIUM;
        assertEquals(longest.getDefaultRange(), ModConfigs.maxDenseAcceleratorRange());
        with(ModConfigs.denseAccelerator(longest).enabled(), false, () ->
                assertEquals(DenseAcceleratorTier.SUPREMIUM.getDefaultRange(), ModConfigs.maxDenseAcceleratorRange()));
        with(ModConfigs.denseAccelerator(DenseAcceleratorTier.INFERIUM).range(), 20, () ->
                assertEquals(20, ModConfigs.maxDenseAcceleratorRange(), "a range set in the config"));
        with(ModConfigs.DENSE_ACCELERATORS_ENABLED, false, () -> assertEquals(0, ModConfigs.maxDenseAcceleratorRange(), "none enabled"));
    }

    @Test
    void redstoneControlIsTheFullestOneOn() {
        assertEquals(RedstoneControl.FULL, ModConfigs.redstoneControl());
        with(ModConfigs.MACHINE_FULL_REDSTONE_CONTROL, false, () -> {
            assertEquals(RedstoneControl.BASIC, ModConfigs.redstoneControl());
            with(ModConfigs.MACHINE_BASIC_REDSTONE_CONTROL, false, () -> assertEquals(RedstoneControl.NATIVE, ModConfigs.redstoneControl()));
        });
        with(ModConfigs.MACHINE_CHANGES_ENABLED, false, () -> assertEquals(RedstoneControl.NATIVE, ModConfigs.redstoneControl()));
    }

    @Test
    void awakenedSupremiumColorIsReadAsRgb() {
        assertEquals(OptionalInt.of(0xE28400), ModConfigs.awakenedSupremiumTooltipColor());
        with(ModConfigs.AWAKENED_SUPREMIUM_ORANGE_COLOR, "#00ff7F", () ->
                assertEquals(OptionalInt.of(0x00FF7F), ModConfigs.awakenedSupremiumTooltipColor()));
    }

    @Test
    void sleepCheckIsGivenInSeconds() {
        with(ModConfigs.GROWTH_ACCELERATOR_SLEEP_CHECK_SECONDS, 3, () -> assertEquals(60, ModConfigs.acceleratorSleepCheckTicks()));
    }

    @Test
    void autoTransferAmountsComeFromTheConfig() {
        with(ModConfigs.MACHINE_AUTO_TRANSFER_INTERVAL, 7, () -> assertEquals(7, ModConfigs.autoTransferInterval()));
        with(ModConfigs.MACHINE_AUTO_INPUT_ITEMS, 3, () -> assertEquals(3, ModConfigs.autoInputItems()));
        with(ModConfigs.MACHINE_AUTO_OUTPUT_ITEMS, 5, () -> assertEquals(5, ModConfigs.autoOutputItems()));
        with(ModConfigs.MACHINE_AUTO_TRANSFER_SCALES_WITH_UPGRADES, false, () -> assertFalse(ModConfigs.autoTransferScalesWithUpgrades()));
    }

    private static String sectionOf(Feature feature) {
        return feature.switches.getFirst().getPath().getFirst();
    }

    private static String otherSection(String section) {
        return ConfigSections.FEATURES.stream().filter(name -> !name.equals(section)).findFirst().orElseThrow();
    }

    @ParameterizedTest
    @MethodSource("features")
    void isOffWithItsSectionNotInOnlyEnable(Feature feature) {
        var section = sectionOf(feature);
        with(ModConfigs.ONLY_ENABLE, List.of(otherSection(section)), () -> assertFalse(feature.on.getAsBoolean(), section + " not listed"));
        with(ModConfigs.ONLY_ENABLE, List.of(otherSection(section), section), () -> {
            assertTrue(feature.on.getAsBoolean(), section + " listed");
            for (var value : feature.switches)
                with(value, false, () -> assertFalse(feature.on.getAsBoolean(), "listed, with " + value.getPath() + " off"));
        });
    }

    @ParameterizedTest
    @MethodSource("detailedArmor")
    void detailedArmorListedStillNeedsItsSwitch(Feature feature) {
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.DETAILED_ARMOR), () -> {
            assertFalse(feature.on.getAsBoolean(), "listing a section doesn't turn it on");
            with(ModConfigs.DETAILED_ARMOR_ENABLED, true, () -> assertTrue(feature.on.getAsBoolean()));
        });
        with(ModConfigs.DETAILED_ARMOR_ENABLED, true, () ->
                with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.MACHINES), () -> assertFalse(feature.on.getAsBoolean())));
    }

    @Test
    void onlyEnableCoversEveryAccessor() {
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.GROWTH_ACCELERATORS), () -> {
            assertTrue(ModConfigs.growthAcceleratorChangesEnabled());
            assertFalse(ModConfigs.isDenseAcceleratorEnabled(DenseAcceleratorTier.TERTIUM));
            assertEquals(0, ModConfigs.maxDenseAcceleratorRange());
            assertEquals(RedstoneControl.NATIVE, ModConfigs.redstoneControl());
            assertFalse(ModConfigs.machinesPauseFarSpawnerAnimation());
            assertFalse(ModConfigs.tinkeringTableHidden());
            assertFalse(ModConfigs.tinkeringTableRejectsItemsWithoutSlots());
            assertFalse(ModConfigs.tinkeringTableLockedSlotsTakeNoEssence());
            assertFalse(ModConfigs.tinkeringTableRearrangesScreen());
            assertFalse(ModConfigs.augmentingTableEnabled());
            assertFalse(ModConfigs.augmentingTableWarnsUnfillableSlots());
            assertFalse(ModConfigs.augmentingTableWarnsNonStacking());
            assertFalse(ModConfigs.augmentStackingTooltipsEnabled());
            assertFalse(ModConfigs.highestAugmentWins(), "highestWins is in AugmentStacking, though not under its enabled");
        });
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.MACHINES), () -> {
            assertFalse(ModConfigs.growthAcceleratorChangesEnabled());
            assertEquals(RedstoneControl.FULL, ModConfigs.redstoneControl());
            assertTrue(ModConfigs.machinesPauseFarSpawnerAnimation());
        });
    }

    @Test
    void highestAugmentWinsFollowsItsSwitchAndListing() {
        assertTrue(ModConfigs.highestAugmentWins());
        with(ModConfigs.AUGMENT_STACKING_ENABLED, false, () -> assertTrue(ModConfigs.highestAugmentWins(), "enabled is only the tooltips"));
        with(ModConfigs.AUGMENT_HIGHEST_WINS, false, () -> assertFalse(ModConfigs.highestAugmentWins()));
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.AUGMENT_STACKING), () -> assertTrue(ModConfigs.highestAugmentWins()));
    }

    @Test
    void onlyEnableIsEmptyByDefault() {
        assertEquals(List.of(), ModConfigs.ONLY_ENABLE.getDefault());
        assertTrue(ConfigSections.FEATURES.stream().allMatch(ModConfigs::listed));
    }

    @Test
    void unknownSectionsInOnlyEnableAreFound() {
        assertEquals(List.of(), ModConfigs.unknownOnlyEnableSections());
        with(ModConfigs.ONLY_ENABLE, List.of(ConfigSections.MACHINES, "Wateringcans", "Armor"), () ->
                assertEquals(List.of("Wateringcans", "Armor"), ModConfigs.unknownOnlyEnableSections()));
    }
}
