package com.mysticalagricultureexpanded.config;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.mysticalagricultureexpanded.config.ConfigSections.AUGMENT_STACKING;
import static com.mysticalagricultureexpanded.config.ConfigSections.DETAILED_ARMOR;
import static com.mysticalagricultureexpanded.config.ConfigSections.MACHINES;
import static com.mysticalagricultureexpanded.config.ConfigSections.TINKERING_TABLE;
import static com.mysticalagricultureexpanded.config.ConfigSections.WATERING_CANS;

/**
 * Which switches each of the mod's mixins serves, so {@link FeatureMixinPlugin} leaves out those of features that are
 * off. A mixin is left out only when every feature it serves is off, which is only allowed when it does exactly
 * nothing with those switches off, so MA runs as it would without it.
 * <p>
 * Some mixins are always applied:
 * <ul>
 *   <li>accessors, and mixins that only add fields and methods other code reads (a block entity's remembered redstone
 *       signal, its side state), so casts to them always work;</li>
 *   <li>{@code GrowthAcceleratorBlockMixin}, which gives MA's Growth Accelerators the block states this mod's
 *       blockstate files use; a server and its players must have the same block states;</li>
 *   <li>mixins for what a server decides for its players, whatever their own config says: the machine screens' tabs
 *       ({@code AbstractContainerScreenMixin}) and JEI's click areas, which move off under the Sides panel.</li>
 * </ul>
 */
final class MixinGates {
    /** For mixins that are always applied. */
    static final Gate ALWAYS = new Gate(List.of(), List.of());

    private static final Gate MACHINE_REDSTONE = Gate.when(machines("enabled"))
            .andAnyOf(machines("fullRedstoneControl"), machines("basicRedstoneControl"), machines("cacheRedstoneSignal"));
    private static final Gate MACHINE_PULSES = Gate.when(machines("enabled"), machines("fullRedstoneControl"));
    private static final Gate HARVESTER = Gate.when(machines("enabled"))
            .andAnyOf(machines("fixHarvesterItemDuplication"), machines("fullRedstoneControl"));
    private static final Gate CLIENT_SYNC = Gate.when(machines("enabled"), machines("skipUnusedClientSync"));
    private static final Gate SOULIUM_SPAWNER = Gate.when(machines("enabled"))
            .andAnyOf(machines("skipUnusedClientSync"), machines("pauseFarSpawnerAnimation"));
    private static final Gate SIDES = Gate.when(machines("enabled"), machines("sideConfiguration"));
    private static final Gate AUTO_TRANSFER = Gate.when(machines("enabled"), machines("sideConfiguration"), machines("autoTransfer"));
    private static final Gate SCREENS = Gate.when(machines("enabled"), machines("rearrangeScreens"));
    private static final Gate INSANIUM_SLOT = Gate.when(machines("enabled"), machines("rearrangeScreens"), machines("hideUnusableInsaniumSlot"));
    private static final Gate PROGRESS = Gate.when(machines("enabled"), machines("fixProgressOverflow"));
    private static final Gate TINKERING_TABLE_SLOTS = Gate.when(path(TINKERING_TABLE, "enabled"))
            .andAnyOf(path(TINKERING_TABLE, "rejectItemsWithoutSlots"), path(TINKERING_TABLE, "lockedSlotsTakeNoEssence"));
    private static final Gate TINKERING_TABLE_SCREEN = Gate.when(path(TINKERING_TABLE, "enabled"), path(TINKERING_TABLE, "rearrangeScreen"));
    private static final Gate HIGHEST_AUGMENT_WINS = Gate.when(path(AUGMENT_STACKING, "highestWins"));
    private static final Gate WATERING_CAN = Gate.when(path(WATERING_CANS, "enabled"))
            .andAnyOf(path(WATERING_CANS, "emptyCanMessage"), path(WATERING_CANS, "growthParticles"));
    private static final Gate EMPTY_CAN_MESSAGE = Gate.when(path(WATERING_CANS, "enabled"), path(WATERING_CANS, "emptyCanMessage"));
    private static final Gate SOFTER_SOUND = Gate.when(path(WATERING_CANS, "enabled"), path(WATERING_CANS, "softerSound"));
    private static final Gate RESHAPED_ARMOR = Gate.when(path(DETAILED_ARMOR, "enabled"))
            .andAnyOf(path(DETAILED_ARMOR, "awakenedSupremiumRingedHelmet"), path(DETAILED_ARMOR, "awakenedSupremiumChainmailChestplate"),
                    path(DETAILED_ARMOR, "awakenedSupremiumPlatedLeggings"), path(DETAILED_ARMOR, "awakenedSupremiumRingedBoots"));

    /** Every mixin, by its class's simple name, in all the mod's mixin configs. */
    private static final Map<String, Gate> GATES = Map.ofEntries(
            // mysticalagricultureexpanded.mixins.json
            Map.entry("AbsorptionAugmentAccessor", ALWAYS),
            Map.entry("AbsorptionAugmentMixin", HIGHEST_AUGMENT_WINS),
            Map.entry("BaseTileEntityBlockMixin", MACHINE_REDSTONE),
            Map.entry("BaseTileEntityMixin", CLIENT_SYNC),
            Map.entry("BaseTileEntityRedstoneMixin", ALWAYS),
            Map.entry("BaseTileEntitySidesMixin", ALWAYS),
            Map.entry("BaseWateringCanItemMixin", WATERING_CAN),
            Map.entry("BlockCapabilityAccessor", ALWAYS),
            Map.entry("BlockEntitySidesMixin", SIDES),
            Map.entry("EssenceWateringCanItemMixin", EMPTY_CAN_MESSAGE),
            Map.entry("GrowthAcceleratorBlockAccessor", ALWAYS),
            Map.entry("GrowthAcceleratorBlockMixin", ALWAYS),
            Map.entry("HarvesterTileEntityAccessor", ALWAYS),
            Map.entry("HarvesterTileEntityMixin", HARVESTER),
            Map.entry("MachineAutoTransferMixin", AUTO_TRANSFER),
            Map.entry("MachinePulseMixin", MACHINE_PULSES),
            Map.entry("MachineRedstoneControlMixin", MACHINE_REDSTONE),
            Map.entry("MachineRedstoneSignalMixin", MACHINE_REDSTONE),
            Map.entry("SlotAccessor", ALWAYS),
            Map.entry("SouliumSpawnerTileEntityMixin", SOULIUM_SPAWNER),
            Map.entry("TinkeringTableSlotMixin", TINKERING_TABLE_SLOTS),
            Map.entry("AbstractContainerScreenAccessor", ALWAYS),
            Map.entry("AbstractContainerScreenMixin", ALWAYS),
            Map.entry("BaseContainerScreenMixin", SCREENS),
            Map.entry("HumanoidArmorLayerAccessor", ALWAYS),
            Map.entry("HumanoidArmorLayerMixin", RESHAPED_ARMOR),
            Map.entry("LivingEntityRendererAccessor", ALWAYS),
            Map.entry("MachineScreenMixin", SCREENS),
            Map.entry("MachineScreenProgressMixin", SCREENS),
            Map.entry("ProgressArrowWidgetMixin", PROGRESS),
            Map.entry("ProgressScaleMixin", PROGRESS),
            Map.entry("SouliumSpawnerScreenMixin", SCREENS),
            Map.entry("StationScreenTitleMixin", SCREENS),
            Map.entry("TinkeringTableScreenMixin", TINKERING_TABLE_SCREEN),
            Map.entry("WateringCanSoundMixin", SOFTER_SOUND),
            // mysticalagricultureexpanded.automation.mixins.json
            Map.entry("AutomationAutoTransferMixin", AUTO_TRANSFER),
            Map.entry("AutomationPulseMixin", MACHINE_PULSES),
            Map.entry("AutomationRedstoneControlMixin", MACHINE_REDSTONE),
            Map.entry("FertilizerTileEntityAccessor", ALWAYS),
            Map.entry("FertilizerTileEntityMixin", MACHINE_REDSTONE),
            Map.entry("InfuserTileEntityMixin", MACHINE_PULSES),
            Map.entry("AutomationMachineScreenMixin", SCREENS),
            Map.entry("InfuserScreenMixin", INSANIUM_SLOT),
            Map.entry("InfuserProgressWidgetMixin", PROGRESS),
            Map.entry("InfuserSelectedWidgetMixin", SCREENS),
            // mysticalagricultureexpanded.jei.mixins.json, mysticalagricultureexpanded.automation.jei.mixins.json
            Map.entry("MysticalAgricultureJeiMixin", ALWAYS),
            Map.entry("AutomationJeiMixin", ALWAYS)
    );

    private MixinGates() { }

    /** The gate of the mixin with this class name; one that isn't listed is always applied. */
    static Gate of(String mixinClassName) {
        return GATES.getOrDefault(mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1), ALWAYS);
    }

    /** The simple names of the mixins listed. */
    static Set<String> mixins() {
        return GATES.keySet();
    }

    private static String machines(String key) {
        return path(MACHINES, key);
    }

    private static String path(String section, String key) {
        return section + "." + key;
    }

    /**
     * The switches a mixin serves: it's left out when the file turns off any of {@code required}, or every one of
     * {@code anyOf} when there are some.
     */
    record Gate(List<String> required, List<String> anyOf) {
        static Gate when(String... required) {
            return new Gate(List.of(required), List.of());
        }

        Gate andAnyOf(String... anyOf) {
            return new Gate(this.required, List.of(anyOf));
        }

        boolean isOff(StartupConfigFile file) {
            return this.required.stream().anyMatch(file::isOff) || !this.anyOf.isEmpty() && this.anyOf.stream().allMatch(file::isOff);
        }

        /** Every switch it names. */
        Stream<String> paths() {
            return Stream.concat(this.required.stream(), this.anyOf.stream());
        }
    }
}
