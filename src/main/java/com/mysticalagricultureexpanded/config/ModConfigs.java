package com.mysticalagricultureexpanded.config;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;

/**
 * Registered as a STARTUP config ({@code config/mysticalagricultureexpanded-common.toml}), so values are readable during
 * registry events and Mystical Agriculture plugin callbacks, not just after world load. Changes need a restart.
 * <p>
 * Every feature has its own section with an {@code enabled} switch. Turning a feature off removes its recipes and hides
 * its items (creative tab and JEI); blocks already placed stop working but are kept, so worlds aren't damaged and
 * turning it back on restores them. {@code General.onlyEnable} can turn off every feature it doesn't list; each
 * accessor checks it. The mixins of a feature the file turns off aren't applied at all ({@link FeatureMixinPlugin}).
 */
public final class ModConfigs {
    /** Upper bound for the configurable range of a Dense Growth Accelerator tier, in blocks. */
    public static final int MAX_DENSE_ACCELERATOR_RANGE = 32;

    public static final ModConfigSpec COMMON;

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ONLY_ENABLE;
    public static final ModConfigSpec.BooleanValue GROWTH_ACCELERATOR_CHANGES_ENABLED;
    public static final ModConfigSpec.BooleanValue GROWTH_ACCELERATOR_GROUP_RUNS;
    public static final ModConfigSpec.BooleanValue GROWTH_ACCELERATOR_SKIP_GROWN_PLANTS;
    public static final ModConfigSpec.BooleanValue GROWTH_ACCELERATOR_GLOW;
    public static final ModConfigSpec.IntValue GROWTH_ACCELERATOR_SLEEP_CHECK_SECONDS;

    public static final ModConfigSpec.BooleanValue DENSE_ACCELERATORS_ENABLED;
    public static final ModConfigSpec.IntValue DENSE_ACCELERATOR_RANDOM_TICKS;
    public static final ModConfigSpec.BooleanValue DENSE_ACCELERATOR_OVERRIDES_NORMAL;
    public static final ModConfigSpec.BooleanValue DENSE_ACCELERATOR_GLOW;
    private static final Map<DenseAcceleratorTier, DenseAcceleratorTierConfig> DENSE_ACCELERATOR_TIERS;

    public static final ModConfigSpec.BooleanValue MACHINE_CHANGES_ENABLED;
    public static final ModConfigSpec.BooleanValue MACHINE_SKIP_CLIENT_SYNC;
    public static final ModConfigSpec.BooleanValue MACHINE_PAUSE_FAR_SPAWNER_ANIMATION;
    public static final ModConfigSpec.IntValue MACHINE_SPAWNER_ANIMATION_RANGE;
    public static final ModConfigSpec.BooleanValue HARVESTER_FIX_DUPLICATION;
    public static final ModConfigSpec.BooleanValue MACHINE_FIX_PROGRESS_OVERFLOW;
    public static final ModConfigSpec.BooleanValue MACHINE_REARRANGE_SCREENS;
    public static final ModConfigSpec.BooleanValue MACHINE_HIDE_UNUSABLE_INSANIUM_SLOT;
    public static final ModConfigSpec.BooleanValue MACHINE_FULL_REDSTONE_CONTROL;
    public static final ModConfigSpec.EnumValue<RedstoneMode> MACHINE_DEFAULT_REDSTONE_MODE;
    public static final ModConfigSpec.BooleanValue MACHINE_BASIC_REDSTONE_CONTROL;
    public static final ModConfigSpec.BooleanValue MACHINE_CACHE_REDSTONE_SIGNAL;
    public static final ModConfigSpec.BooleanValue MACHINE_SHOW_WORKING_AREA;
    public static final ModConfigSpec.BooleanValue MACHINE_SHOW_UPGRADE_EFFECTS;
    public static final ModConfigSpec.BooleanValue MACHINE_SIDE_CONFIGURATION;
    public static final ModConfigSpec.BooleanValue MACHINE_AUTO_TRANSFER;
    public static final ModConfigSpec.IntValue MACHINE_AUTO_TRANSFER_INTERVAL;
    public static final ModConfigSpec.IntValue MACHINE_AUTO_INPUT_ITEMS;
    public static final ModConfigSpec.IntValue MACHINE_AUTO_OUTPUT_ITEMS;
    public static final ModConfigSpec.BooleanValue MACHINE_AUTO_TRANSFER_SCALES_WITH_UPGRADES;

    public static final ModConfigSpec.BooleanValue TINKERING_TABLE_CHANGES_ENABLED;
    public static final ModConfigSpec.BooleanValue TINKERING_TABLE_LOCKED_SLOTS_TAKE_NO_ESSENCE;
    public static final ModConfigSpec.BooleanValue TINKERING_TABLE_REJECT_ITEMS_WITHOUT_SLOTS;
    public static final ModConfigSpec.BooleanValue TINKERING_TABLE_REARRANGE_SCREEN;
    public static final ModConfigSpec.BooleanValue TINKERING_TABLE_HIDE_TABLE;

    public static final ModConfigSpec.BooleanValue AUGMENTING_TABLE_ENABLED;
    public static final ModConfigSpec.BooleanValue AUGMENTING_TABLE_WARN_UNFILLABLE;
    public static final ModConfigSpec.BooleanValue AUGMENTING_TABLE_WARN_NON_STACKING;
    public static final ModConfigSpec.BooleanValue AUGMENTING_TABLE_LIST_AUGMENTS;
    public static final ModConfigSpec.BooleanValue AUGMENTING_TABLE_LIST_IDLE_AUGMENTS;
    public static final ModConfigSpec.BooleanValue AUGMENT_STACKING_ENABLED;
    public static final ModConfigSpec.BooleanValue AUGMENT_HIGHEST_WINS;

    public static final ModConfigSpec.BooleanValue AWAKENED_SUPREMIUM_ORANGE_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> AWAKENED_SUPREMIUM_ORANGE_COLOR;

    public static final ModConfigSpec.BooleanValue TOOLTIP_FULL_STOPS_ENABLED;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> TOOLTIP_FULL_STOPS_MODS;

    public static final ModConfigSpec.BooleanValue WATERING_CAN_CHANGES_ENABLED;
    public static final ModConfigSpec.BooleanValue WATERING_CAN_SHOW_FILLED;
    public static final ModConfigSpec.BooleanValue WATERING_CAN_GROWTH_PARTICLES;
    public static final ModConfigSpec.BooleanValue WATERING_CAN_PARTICLES_ONLY_GROWING;
    public static final ModConfigSpec.IntValue WATERING_CAN_PARTICLE_COUNT;
    public static final ModConfigSpec.DoubleValue WATERING_CAN_PARTICLE_SIZE;
    public static final ModConfigSpec.ConfigValue<String> WATERING_CAN_PARTICLE_COLOR;
    public static final ModConfigSpec.BooleanValue WATERING_CAN_SOFTER_SOUND;
    public static final ModConfigSpec.DoubleValue WATERING_CAN_SOUND_VOLUME;
    public static final ModConfigSpec.DoubleValue WATERING_CAN_SOUND_PITCH;
    public static final ModConfigSpec.IntValue WATERING_CAN_SOUND_FADE_IN_TICKS;
    public static final ModConfigSpec.BooleanValue WATERING_CAN_EMPTY_MESSAGE;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_ENABLED;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_SHOULDER_PLATES;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_HORNS;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_RINGED_HELMET;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_CHAINMAIL_CHESTPLATE;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_PLATED_LEGGINGS;
    public static final ModConfigSpec.BooleanValue DETAILED_ARMOR_RINGED_BOOTS;

    /** Config values of one Dense Growth Accelerator tier. */
    public record DenseAcceleratorTierConfig(ModConfigSpec.BooleanValue enabled, ModConfigSpec.IntValue range) { }

    static {
        final var common = new ModConfigSpec.Builder();

        common.comment("Settings for the whole mod.").push(ConfigSections.GENERAL);
        ONLY_ENABLE = common
                .comment("Leave empty to set each feature with its own section's enabled switch. To have only a few features,",
                        "list their sections, e.g. [\"Machines\", \"WateringCans\"]: every section not listed is then off, including",
                        "ones a later version adds. A listed section still follows its own switches. Sections: "
                                + String.join(", ", ConfigSections.FEATURES) + ".")
                .defineListAllowEmpty(ConfigSections.ONLY_ENABLE, List.of(), () -> ConfigSections.MACHINES, value -> value instanceof String);
        common.pop();

        common.comment("Performance and quality-of-life changes to Mystical Agriculture's own Growth Accelerators. Growth",
                        "speed is unchanged.")
                .push(ConfigSections.GROWTH_ACCELERATORS);
        GROWTH_ACCELERATOR_CHANGES_ENABLED = common
                .comment("Turns all of these changes on or off. When off, MA's Growth Accelerators work exactly as in MA",
                        "(apart from DenseGrowthAccelerators.overrideNormalAccelerators).")
                .define("enabled", true);
        GROWTH_ACCELERATOR_GROUP_RUNS = common
                .comment("Whether an unbroken vertical run of Growth Accelerators is ticked as one unit by its top block,",
                        "searching the column once per cycle instead of once per block. The blocks below the top one",
                        "only check in every sleepCheckSeconds.")
                .define("groupRuns", true);
        GROWTH_ACCELERATOR_SKIP_GROWN_PLANTS = common
                .comment("Whether Growth Accelerators stop giving random ticks to a plant once it's fully grown.")
                .define("skipGrownPlants", true);
        GROWTH_ACCELERATOR_GLOW = common
                .comment("Whether Growth Accelerators light up while they have a plant in range.")
                .define("glowWhenActive", true);
        GROWTH_ACCELERATOR_SLEEP_CHECK_SECONDS = common
                .comment("How often, in seconds, the Growth Accelerators below the top of a run check in while groupRuns is",
                        "on. They do nothing then; it only makes them pick up again on their own if groupRuns is turned",
                        "off or this mod is removed.")
                .defineInRange("sleepCheckSeconds", 600, 30, 3600);
        common.pop();

        common.comment("Dense Growth Accelerators: 9 of MA's Growth Accelerators of one tier in a single block, with 1/9 of the range.")
                .push(ConfigSections.DENSE_GROWTH_ACCELERATORS);
        DENSE_ACCELERATORS_ENABLED = common
                .comment("Turns all Dense Growth Accelerators on or off. When off, their recipes are removed, they're hidden",
                        "from the creative tab and JEI, and placed ones stop working (they can still be uncrafted).")
                .define("enabled", true);
        DENSE_ACCELERATOR_RANDOM_TICKS = common
                .comment("Random ticks each Dense Growth Accelerator gives its plant per accelerator cycle (a normal one gives 1).",
                        "The accelerator cycle length is MA's growthAcceleratorCooldown. Doesn't change the crafting recipe.")
                .defineInRange("randomTicksPerCycle", 9, 1, 64);
        DENSE_ACCELERATOR_OVERRIDES_NORMAL = common
                .comment("Whether MA's normal Growth Accelerators skip plants a Dense one is boosting, so the two can't be",
                        "stacked on the same plant.")
                .define("overrideNormalAccelerators", true);
        DENSE_ACCELERATOR_GLOW = common
                .comment("Whether Dense Growth Accelerators light up (glowing vents) while they have a plant in range.")
                .define("glowWhenActive", true);
        DENSE_ACCELERATOR_TIERS = defineDenseAcceleratorTiers(common);
        common.pop();

        common.comment("Performance, bug fixes, redstone control and working areas for the machines of Mystical Agriculture",
                        "and Mystical Automation.")
                .push(ConfigSections.MACHINES);
        MACHINE_CHANGES_ENABLED = common
                .comment("Turns all of these changes on or off. When off, the machines work exactly as in their own mods.")
                .define("enabled", true);
        MACHINE_SKIP_CLIENT_SYNC = common
                .comment("Stops the Harvester, Essence Furnace, Soul Extractor, Seed Reprocessor and Ore Infuser sending",
                        "their whole contents to nearby players every tick while they run, which nothing on the client",
                        "uses (their screens are synced separately). The Soulium Spawner only sends when its recipe,",
                        "the mob shown in its cage, changes, and then only the recipe.")
                .define("skipUnusedClientSync", true);
        MACHINE_PAUSE_FAR_SPAWNER_ANIMATION = common
                .comment("Stops the mob in the Soulium Spawner's cage spinning, and its flame particles, while no player",
                        "is within spawnerAnimationRange blocks of it, like vanilla spawners. Saves the client work for",
                        "spawners nobody is near; they keep spawning. Only changes what players see, so it can differ",
                        "between a server and its players.")
                .define("pauseFarSpawnerAnimation", true);
        MACHINE_SPAWNER_ANIMATION_RANGE = common
                .comment("How near, in blocks, a player has to be for the Soulium Spawner to animate, with",
                        "pauseFarSpawnerAnimation. Vanilla spawners use 16.")
                .defineInRange("spawnerAnimationRange", 16, 1, 64);
        HARVESTER_FIX_DUPLICATION = common
                .comment("Fixes MA's Harvester creating extra items when a drop is split between a partly filled slot",
                        "and an empty one.")
                .define("fixHarvesterItemDuplication", true);
        MACHINE_FIX_PROGRESS_OVERFLOW = common
                .comment("Keeps the progress arrows and bars of MA's and Mystical Automation's machine screens inside",
                        "their frame. A machine stopped part way through an operation, then given a faster upgrade, has",
                        "more progress than its new operation time, and its arrow reaches across the screen until it runs",
                        "again. Only changes how the screens look.")
                .define("fixProgressOverflow", true);
        MACHINE_REARRANGE_SCREENS = common
                .comment("Rearranges the screens of MA's Essence Furnace, Seed Reprocessor, Soul Extractor, Ore Infuser,",
                        "Soulium Spawner and Harvester, and of Mystical Automation's machines: the energy bar and the",
                        "fuel slot in a column on the left, the title lined up with the top of the bar, and the machine's",
                        "slots centred. The burn flame is left out; an empty fuel slot shows a coal outline, and the fuel",
                        "left while the mouse is over it. The Enchanter's and Tinkering Table's titles are lowered to",
                        "match. Only changes how the screens look, so it can differ between a server and its players.")
                .define("rearrangeScreens", true);
        MACHINE_HIDE_UNUSABLE_INSANIUM_SLOT = common
                .comment("Only with rearrangeScreens: leaves the Insanium slot, its progress bar and its selection button",
                        "off Mystical Automation's Infuser screen when Mystical Agradditions isn't installed, since the",
                        "Infuser can't make Insanium essence without it. Only changes how the screen looks.")
                .define("hideUnusableInsaniumSlot", true);
        MACHINE_FULL_REDSTONE_CONTROL = common
                .comment("Gives each fuel-powered machine of MA and Mystical Automation its own redstone mode, set from",
                        "a tab on top of its screen: ignore redstone, pause when powered, run when powered, one",
                        "operation per redstone pulse, or off. Covers the Harvester, Essence Furnace, Seed Reprocessor,",
                        "Soul Extractor, Ore Infuser and Soulium Spawner, and Automation's Farmer, Fertilizer, Infuser,",
                        "Crafter, Infusion Altarnator, Awakening Altarnator and Enchanternator. A stopped machine keeps",
                        "burning fuel and keeps its progress. When off, basicRedstoneControl applies; modes already set",
                        "are kept for when it's back on.")
                .define("fullRedstoneControl", true);
        MACHINE_DEFAULT_REDSTONE_MODE = common
                .comment("The redstone mode of machines nobody has set one for, with fullRedstoneControl.",
                        "PAUSE_WHEN_POWERED is what MA's Harvester and Soulium Spawner do on their own.")
                .defineEnum("defaultRedstoneMode", RedstoneMode.PAUSE_WHEN_POWERED);
        MACHINE_BASIC_REDSTONE_CONTROL = common
                .comment("Only when fullRedstoneControl is off: makes the Essence Furnace, Seed Reprocessor, Soul",
                        "Extractor and Ore Infuser, and Mystical Automation's Farmer, Infuser, Crafter, Infusion",
                        "Altarnator, Awakening Altarnator and Enchanternator pause while they get a redstone signal, like",
                        "MA's Harvester and Soulium Spawner and Automation's Fertilizer already do. With both off, the",
                        "machines react to redstone as in their own mods.")
                .define("basicRedstoneControl", true);
        MACHINE_CACHE_REDSTONE_SIGNAL = common
                .comment("Machines that pause on a redstone signal remember it and only check it again when a block next",
                        "to them changes, instead of checking every tick.")
                .define("cacheRedstoneSignal", true);
        MACHINE_SHOW_WORKING_AREA = common
                .comment("Adds a Show Working Area tab to the screens of MA's Harvester and Soulium Spawner and Mystical",
                        "Automation's Fertilizer. While it's on, the player sees the blocks the machine works on as a",
                        "white box in the world, and the Harvester's and Fertilizer's next block in green, even with the",
                        "screen closed. Only the player who turned it on sees it.")
                .define("showWorkingArea", true);
        MACHINE_SHOW_UPGRADE_EFFECTS = common
                .comment("While a machine's screen is open, the tooltips of machine upgrades (with Shift) show what",
                        "each stat comes to on that machine: its operation time, fuel usage, energy per operation, fuel",
                        "capacity and area before and after the upgrade, with the area struck out on machines that",
                        "have none. The empty upgrade slot shows the machine's stats without an upgrade. Only changes",
                        "how tooltips look, so it can differ between a server and its players.")
                .define("showUpgradeEffects", true);
        MACHINE_SIDE_CONFIGURATION = common
                .comment("Adds a Sides tab to the screens of MA's and Mystical Automation's fuel-powered machines, showing",
                        "the machine in 3D. Clicking a side sets what it lets in and out: inputs, fuel, outputs, inputs",
                        "and outputs, or nothing (pipes and cables don't connect). Sides left on Default work as in the",
                        "machine's own mod. Sides turn with the machine. When off, every side works as in its own mod;",
                        "sides already set are kept for when it's back on.")
                .define("sideConfiguration", true);
        MACHINE_AUTO_TRANSFER = common
                .comment("Only with sideConfiguration: lets each machine pull its inputs and fuel from the blocks next to",
                        "its input and fuel sides, and push what it made into the blocks next to its output sides, set",
                        "from the Sides tab. A machine paused by redstone keeps moving items.")
                .define("autoTransfer", true);
        MACHINE_AUTO_TRANSFER_INTERVAL = common
                .comment("Ticks between a machine's item moves. Machines with nothing to move wait longer, up to 8 times",
                        "this, until something changes.")
                .defineInRange("autoTransferInterval", 20, 1, 200);
        MACHINE_AUTO_INPUT_ITEMS = common
                .comment("Items a machine pulls in through each input side per move, without an upgrade. Fuel sides pull",
                        "as many times more as the machine's upgrade multiplies its fuel usage.")
                .defineInRange("autoInputItems", 16, 1, 1024);
        MACHINE_AUTO_OUTPUT_ITEMS = common
                .comment("Items a machine pushes out through each output side per move, without an upgrade.")
                .defineInRange("autoOutputItems", 32, 1, 1024);
        MACHINE_AUTO_TRANSFER_SCALES_WITH_UPGRADES = common
                .comment("Multiplies autoInputItems and autoOutputItems by how much faster the machine's upgrade makes",
                        "it, so a fast machine is kept fed and emptied.")
                .define("autoTransferScalesWithUpgrades", true);
        common.pop();

        common.comment("Changes to Mystical Agriculture's Tinkering Table.")
                .push(ConfigSections.TINKERING_TABLE);
        TINKERING_TABLE_CHANGES_ENABLED = common
                .comment("Turns all of these changes on or off. When off, the Tinkering Table works exactly as in MA.")
                .define("enabled", true);
        TINKERING_TABLE_LOCKED_SLOTS_TAKE_NO_ESSENCE = common
                .comment("Keeps shift-clicked elemental essence out of the padlocked essence slots. MA puts it in them",
                        "while the item in the table doesn't take essence, or with no item in it, where it can't be seen.",
                        "Up to the server's config.")
                .define("lockedSlotsTakeNoEssence", true);
        TINKERING_TABLE_REJECT_ITEMS_WITHOUT_SLOTS = common
                .comment("Keeps items out of the table that have no augment slots and don't take elemental essence, as",
                        "nothing can be done with them there. Every tool and armor piece of MA and Mystical Agradditions",
                        "has at least one augment slot, so this is for other mods' items. Up to the server's config.")
                .define("rejectItemsWithoutSlots", true);
        TINKERING_TABLE_REARRANGE_SCREEN = common
                .comment("Lays out the screen anew: the item on the left, its augment slots side by side right of it at",
                        "the top under an Augments heading, and the four elemental essence slots in a row under them. The",
                        "arrows go. Only changes how the screen looks, so each player's config decides.")
                .define("rearrangeScreen", true);
        TINKERING_TABLE_HIDE_TABLE = common
                .comment("Takes the Tinkering Table out of the game: no recipe, and gone from the creative tab and JEI.",
                        "This mod is replacing it with two tables of its own. Tables already placed still work,",
                        "so nothing in them is lost. Turn this off to keep the table. Up to the server's config for the",
                        "recipe, and each player's for the creative tab and JEI.")
                .define("hideTable", true);
        common.pop();

        common.comment("The Augmenting Table: puts augments on tools and armor, and takes them off.")
                .push(ConfigSections.AUGMENTING_TABLE);
        AUGMENTING_TABLE_ENABLED = common
                .comment("Turns the table on or off. When off, it has no recipe and is gone from the creative tab and JEI,",
                        "and placed tables don't open. Whatever is in one stays in it.")
                .define("enabled", true);
        AUGMENTING_TABLE_WARN_UNFILLABLE = common
                .comment("Shows an augment slot in red, with a tooltip saying why, when no augment can usefully go in it: none",
                        "that is turned on fits the equipment, or all that fit don't stack with the augments already on it.",
                        "Only changes how the screen looks, so it can differ between a server and its players.")
                .define("warnUnfillableSlots", true);
        AUGMENTING_TABLE_WARN_NON_STACKING = common
                .comment("Shows an augment slot in amber, with a tooltip saying why, when the augment in it does nothing because",
                        "another of its kind is on the equipment and the two don't stack, like two Health Boosts. Only changes",
                        "how the screen looks, so it can differ between a server and its players.")
                .define("warnNonStackingAugments", true);
        AUGMENTING_TABLE_LIST_AUGMENTS = common
                .comment("Hovering over an empty augment slot lists the augments applicable to the equipment: those it takes at its",
                        "tier, turned on, and that stack with its equipped augments.",
                        "Only changes how the screen looks, so it can differ between a server and its players.")
                .define("listAugments", true);
        AUGMENTING_TABLE_LIST_IDLE_AUGMENTS = common
                .comment("Also lists, under the applicable ones, the augments that fit but won't stack with the equipment's",
                        "equipped augments. Off = they're only counted. Needs listAugments.")
                .define("listAugmentsThatDoNothing", false);
        common.pop();

        common.comment("How Mystical Agriculture's augments of one kind that don't stack behave, and what their tooltips say about it.")
                .push(ConfigSections.AUGMENT_STACKING);
        AUGMENT_STACKING_ENABLED = common
                .comment("Turns the line on or off. Armor augments that don't stack count once across all the armor a player",
                        "wears; tool augments that don't stack count once per tool; Speed and Attack AOE add up. Only changes",
                        "how tooltips look, so it can differ between a server and its players.")
                .define("enabled", true);
        AUGMENT_HIGHEST_WINS = common
                .comment("Of two Strength augments on one tool, or two Absorption augments across a player's armor, makes the",
                        "higher one work. In Mystical Agriculture the one in the earlier slot (or, for Absorption, on the armor",
                        "piece that ticks first) works, even if it's the lower. Set it the same on a server and its players, or",
                        "the Augmenting Table's amber warning can point at the wrong one.")
                .define("highestWins", true);
        common.pop();

        common.comment("Shows the values in the tooltips of Awakened Supremium items and blocks (ranges, machine upgrade",
                        "stats) in Awakened Supremium's orange instead of Supremium's red. Tiers stay red, since Awakened",
                        "Supremium is still tier 5. Only changes how tooltips look, so it can differ between a server and",
                        "its players.")
                .push(ConfigSections.AWAKENED_SUPREMIUM_COLOR);
        AWAKENED_SUPREMIUM_ORANGE_ENABLED = common
                .comment("Turns the orange on or off. When off, these values are red as in Mystical Agriculture.")
                .define("enabled", true);
        AWAKENED_SUPREMIUM_ORANGE_COLOR = common
                .comment("The color, as #RRGGBB. The default is the brightest orange of Awakened Supremium Essence.")
                .define("color", "#E28400", value -> value instanceof String s && s.matches("#[0-9A-Fa-f]{6}"));
        common.pop();

        common.comment("Takes the full stop off the end of tooltip lines (\"Grants Strength I.\" reads \"Grants Strength I\"), as",
                        "this mod writes its own. Full stops inside a line and an ellipsis at its end stay. Only changes how",
                        "tooltips look, so it can differ between a server and its players.")
                .push(ConfigSections.TOOLTIP_FULL_STOPS);
        TOOLTIP_FULL_STOPS_ENABLED = common
                .comment("Turns it on or off. When off, tooltip lines end as their mod wrote them.")
                .define("enabled", true);
        TOOLTIP_FULL_STOPS_MODS = common
                .comment("The mods, by id, whose items' tooltip lines lose their full stop.")
                .defineListAllowEmpty("mods", List.of("mysticalagriculture", "mysticalagradditions", "mysticalautomation"),
                        () -> "mysticalagriculture", value -> value instanceof String s && s.matches("[a-z0-9_.-]+"));
        common.pop();

        common.comment("Changes to Mystical Agriculture's watering cans, the basic one and the six essence ones.")
                .push(ConfigSections.WATERING_CANS);
        WATERING_CAN_CHANGES_ENABLED = common
                .comment("Turns all of these changes on or off. When off, the watering cans work exactly as in MA.")
                .define("enabled", true);
        WATERING_CAN_SHOW_FILLED = common
                .comment("Shows water along the top of a can while it's filled, in the inventory, the hotbar and the",
                        "hand. An empty can looks as in MA. Only changes how the can looks, so each player's config decides.")
                .define("showFilled", true);
        WATERING_CAN_GROWTH_PARTICLES = common
                .comment("Shows small pink sparkles, like a smaller bone meal's, on each plant a can gives a growth tick to.",
                        "Up to the server's config, apart from particleSize and particleColor.")
                .define("growthParticles", true);
        WATERING_CAN_PARTICLES_ONLY_GROWING = common
                .comment("Shows the sparkles only on plants still growing. When off, they also show on fully grown crops",
                        "and on grass, moss and the like, which the can ticks too.")
                .define("particlesOnlyOnGrowingPlants", true);
        WATERING_CAN_PARTICLE_COUNT = common
                .comment("Sparkles on each plant per growth tick. Bone meal shows 15.")
                .defineInRange("particlesPerPlant", 2, 1, 15);
        WATERING_CAN_PARTICLE_SIZE = common
                .comment("Size of the sparkles, as a fraction of bone meal's. Each player's config decides.")
                .defineInRange("particleSize", 0.5, 0.1, 1.0);
        WATERING_CAN_PARTICLE_COLOR = common
                .comment("Color of the sparkles, as #RRGGBB. The default is the pink of MA's Fertilized Essence; bone meal's",
                        "green is #00E696. Each player's config decides.")
                .define("particleColor", "#E564D4", value -> value instanceof String s && s.matches("#[0-9A-Fa-f]{6}"));
        WATERING_CAN_SOFTER_SOUND = common
                .comment("Plays the watering sound with the volume and pitch below, fading in when it starts, so it's easier",
                        "on the ears when a can is used a lot. When off, it plays as in MA. Each player's config decides.")
                .define("softerSound", true);
        WATERING_CAN_SOUND_VOLUME = common
                .comment("Volume of the watering sound. MA plays it at 0.5. 0 mutes it.")
                .defineInRange("soundVolume", 0.25, 0.0, 1.0);
        WATERING_CAN_SOUND_PITCH = common
                .comment("Pitch of the watering sound. MA plays it at 1.0; lower is deeper and duller.")
                .defineInRange("soundPitch", 0.9, 0.5, 2.0);
        WATERING_CAN_SOUND_FADE_IN_TICKS = common
                .comment("Ticks the watering sound takes to fade in to its volume when it starts (20 ticks = 1 second).",
                        "0 starts it at full volume, as in MA.")
                .defineInRange("soundFadeInTicks", 10, 0, 40);
        WATERING_CAN_EMPTY_MESSAGE = common
                .comment("Says above the hotbar to fill the can at a water source first when an empty can is used on a",
                        "plant, a block or the air. MA says nothing. Up to the server's config.")
                .define("emptyCanMessage", true);
        common.pop();

        common.comment("Detailed armor: more detailed models for Mystical Agriculture's armor as worn. They only change how armor",
                        "looks, so each player's config decides. Off by default.")
                .push(ConfigSections.DETAILED_ARMOR);
        DETAILED_ARMOR_ENABLED = common
                .comment("Turns all of these changes on or off. Off by default: then worn armor looks exactly as in MA. When on,",
                        "each change below is on unless turned off.")
                .define("enabled", false);
        DETAILED_ARMOR_SHOULDER_PLATES = common
                .comment("Gives the Awakened Supremium chestplate raised, layered shoulder plates, as on its item, on players,",
                        "mannequins, armor stands and mobs. Not on babies or small armor stands. When off, it looks as in MA.")
                .define("awakenedSupremiumShoulderPlates", true);
        DETAILED_ARMOR_HORNS = common
                .comment("Gives the Awakened Supremium helmet a pair of twisted, ringed horns rising from its temples, as on its",
                        "item, each with a smaller horn branching back from under it, on players, mannequins, armor stands and",
                        "mobs. Not on babies or small armor stands. When off, it looks as in MA.")
                .define("awakenedSupremiumHorns", true);
        DETAILED_ARMOR_RINGED_HELMET = common
                .comment("Reshapes the Awakened Supremium helmet from small parts, as its horns are: walls with cut corners under a",
                        "stepped top, raised rings at the brow, middle and top, a ridged crest, a nose guard, cheek guards and a banded",
                        "neck guard. On players, mannequins, armor stands and mobs; not on babies or small armor stands. Its trims",
                        "don't show. When off, it looks as in MA.")
                .define("awakenedSupremiumRingedHelmet", true);
        DETAILED_ARMOR_CHAINMAIL_CHESTPLATE = common
                .comment("Reshapes the Awakened Supremium chestplate into a mail shirt over the torso and arms, with a raised collar,",
                        "belt and hem, a ridged keel down the front and back, elbow rings and flared cuffs. On players, mannequins,",
                        "armor stands and mobs; not on babies or small armor stands. Its trims don't show. When off, it looks as in MA.")
                .define("awakenedSupremiumChainmailChestplate", true);
        DETAILED_ARMOR_PLATED_LEGGINGS = common
                .comment("Reshapes the Awakened Supremium leggings into plate over the legs: three lames round each thigh, a raised",
                        "knee ring with a ridged plate and a fan, a ridged shin plate and a hem inside the boots, and a belted waist",
                        "that the reshaped chestplate's hem covers. On players, mannequins, armor stands and mobs; not on babies or",
                        "small armor stands. Its trims don't show. When off, it looks as in MA.")
                .define("awakenedSupremiumPlatedLeggings", true);
        DETAILED_ARMOR_RINGED_BOOTS = common
                .comment("Reshapes the Awakened Supremium boots from small parts: walls with cut corners under a flared cuff, two",
                        "raised rings down the shin, a fan with a boss over the ankle, a ridged toe cap, a sole standing out round",
                        "the foot and a heel. On players, mannequins, armor stands and mobs; not on babies or small armor stands. Its",
                        "trims don't show. When off, it looks as in MA.")
                .define("awakenedSupremiumRingedBoots", true);
        common.pop();

        COMMON = common.build();
    }

    private ModConfigs() { }

    /**
     * Whether a feature's section is allowed on by {@code General.onlyEnable}. Every accessor of a feature checks it,
     * through {@link #on}, so a section left out of a non-empty list is off whatever its own switches say.
     */
    public static boolean listed(String section) {
        return ConfigSections.listed(ONLY_ENABLE.get(), section);
    }

    /** Whether a feature's {@code enabled} switch is on and its section is {@link #listed}. */
    private static boolean on(ModConfigSpec.BooleanValue enabled) {
        return enabled.get() && listed(enabled.getPath().getFirst());
    }

    /** The names in {@code General.onlyEnable} that aren't a feature's section, such as a misspelled one. */
    public static List<String> unknownOnlyEnableSections() {
        return ONLY_ENABLE.get().stream().map(String::valueOf).filter(name -> !ConfigSections.FEATURES.contains(name)).toList();
    }

    /** Whether the changes to MA's own Growth Accelerators are on (see {@code GrowthAcceleratorBlockMixin}). */
    public static boolean growthAcceleratorChangesEnabled() {
        return on(GROWTH_ACCELERATOR_CHANGES_ENABLED);
    }

    private static Map<DenseAcceleratorTier, DenseAcceleratorTierConfig> defineDenseAcceleratorTiers(ModConfigSpec.Builder common) {
        var tiers = new EnumMap<DenseAcceleratorTier, DenseAcceleratorTierConfig>(DenseAcceleratorTier.class);

        for (var tier : DenseAcceleratorTier.values()) {
            common.push(tier.getName());
            var enabled = common
                    .comment("Turns this tier on or off (see DenseGrowthAccelerators.enabled for what that means).")
                    .define("enabled", true);
            var range = common
                    .comment("How many blocks below the plant's soil this tier still reaches. A crux or gap directly",
                            "under the soil doesn't count. Default: MA's range for this tier divided by 9.")
                    .defineInRange("range", tier.getDefaultRange(), 1, MAX_DENSE_ACCELERATOR_RANGE);
            common.pop();
            tiers.put(tier, new DenseAcceleratorTierConfig(enabled, range));
        }

        return Collections.unmodifiableMap(tiers);
    }

    public static DenseAcceleratorTierConfig denseAccelerator(DenseAcceleratorTier tier) {
        return DENSE_ACCELERATOR_TIERS.get(tier);
    }

    /** Whether this Dense Growth Accelerator tier is on: both the feature and the tier are enabled. */
    public static boolean isDenseAcceleratorEnabled(DenseAcceleratorTier tier) {
        return on(DENSE_ACCELERATORS_ENABLED) && denseAccelerator(tier).enabled().get();
    }

    /** The longest range of any enabled Dense Growth Accelerator tier, or 0 if none is enabled. */
    public static int maxDenseAcceleratorRange() {
        return Arrays.stream(DenseAcceleratorTier.values())
                .filter(ModConfigs::isDenseAcceleratorEnabled)
                .mapToInt(tier -> denseAccelerator(tier).range().get())
                .max()
                .orElse(0);
    }

    /** Whether MA's normal Growth Accelerators should check for Dense ones boosting their plant. */
    public static boolean denseAcceleratorsOverrideNormal() {
        return on(DENSE_ACCELERATORS_ENABLED) && DENSE_ACCELERATOR_OVERRIDES_NORMAL.get();
    }

    /** Whether MA's Growth Accelerators are ticked a run at a time (see {@code GrowthAcceleratorBlockMixin}). */
    public static boolean groupsAcceleratorRuns() {
        return on(GROWTH_ACCELERATOR_CHANGES_ENABLED) && GROWTH_ACCELERATOR_GROUP_RUNS.get();
    }

    /** Whether MA's Growth Accelerators stop giving random ticks to fully grown plants. */
    public static boolean acceleratorsSkipGrownPlants() {
        return on(GROWTH_ACCELERATOR_CHANGES_ENABLED) && GROWTH_ACCELERATOR_SKIP_GROWN_PLANTS.get();
    }

    /** Whether MA's Growth Accelerators light up while they have a plant in range. */
    public static boolean acceleratorsGlow() {
        return on(GROWTH_ACCELERATOR_CHANGES_ENABLED) && GROWTH_ACCELERATOR_GLOW.get();
    }

    /** How often the blocks below the top of a run of MA's Growth Accelerators check in, in ticks. */
    public static int acceleratorSleepCheckTicks() {
        return GROWTH_ACCELERATOR_SLEEP_CHECK_SECONDS.get() * 20;
    }

    /** Whether MA's Harvester puts only the rest of a split drop into an empty slot (see {@code HarvesterTileEntityMixin}). */
    public static boolean harvesterFixesDuplication() {
        return on(MACHINE_CHANGES_ENABLED) && HARVESTER_FIX_DUPLICATION.get();
    }

    /** Whether machine screens keep their progress arrows and bars inside their frame (see {@code ProgressScaleMixin}). */
    public static boolean machinesFixProgressOverflow() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_FIX_PROGRESS_OVERFLOW.get();
    }

    /** Whether MA's machine screens use the layout of {@code MachineScreenLayout}. */
    public static boolean machinesRearrangeScreens() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_REARRANGE_SCREENS.get();
    }

    /** Whether the rearranged Infuser screen leaves out its Insanium slot when it can't make Insanium essence. */
    public static boolean infuserHidesUnusableInsaniumSlot() {
        return machinesRearrangeScreens() && MACHINE_HIDE_UNUSABLE_INSANIUM_SLOT.get();
    }

    /** Whether MA's machines skip the client updates nothing reads (see {@code MachineClientSync}). */
    public static boolean machinesSkipUnusedClientSync() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_SKIP_CLIENT_SYNC.get();
    }

    /** Whether the Soulium Spawner stops animating with no player near (see {@code SouliumSpawnerTileEntityMixin}). */
    public static boolean machinesPauseFarSpawnerAnimation() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_PAUSE_FAR_SPAWNER_ANIMATION.get();
    }

    /** How near, in blocks, a player has to be for the Soulium Spawner to animate. */
    public static int spawnerAnimationRange() {
        return MACHINE_SPAWNER_ANIMATION_RANGE.get();
    }

    /** Whether the machines have full redstone control: each its own mode, set on its screen. */
    public static boolean machinesFullRedstoneControl() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_FULL_REDSTONE_CONTROL.get();
    }

    /** Whether the machines have basic redstone control, each pausing on a signal: only without full control. */
    public static boolean machinesBasicRedstoneControl() {
        return on(MACHINE_CHANGES_ENABLED) && !MACHINE_FULL_REDSTONE_CONTROL.get() && MACHINE_BASIC_REDSTONE_CONTROL.get();
    }

    /** The redstone mode of machines nobody has set one for, under full redstone control. */
    public static RedstoneMode defaultRedstoneMode() {
        return MACHINE_DEFAULT_REDSTONE_MODE.get();
    }

    /** Whether machines remember their redstone signal between neighbor changes (see {@code MachineRedstone}). */
    public static boolean machinesCacheRedstoneSignal() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_CACHE_REDSTONE_SIGNAL.get();
    }

    /** Whether machine screens get the Show Working Area tab (see {@code WorkingAreaWatchers}). */
    public static boolean machinesShowWorkingArea() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_SHOW_WORKING_AREA.get();
    }

    /** Whether machine upgrade tooltips show what they do on the open machine (see {@code UpgradeTooltips}). */
    public static boolean machinesShowUpgradeEffects() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_SHOW_UPGRADE_EFFECTS.get();
    }

    /** Whether machine sides can be configured (see {@code MachineSides}). */
    public static boolean machinesSideConfiguration() {
        return on(MACHINE_CHANGES_ENABLED) && MACHINE_SIDE_CONFIGURATION.get();
    }

    /** Whether machines can move items in and out of their configured sides by themselves (see {@code AutoTransfer}). */
    public static boolean machinesAutoTransfer() {
        return machinesSideConfiguration() && MACHINE_AUTO_TRANSFER.get();
    }

    /** Ticks between a machine's item moves with auto-transfer. */
    public static int autoTransferInterval() {
        return MACHINE_AUTO_TRANSFER_INTERVAL.get();
    }

    /** Items a machine pulls in through each input side per move, without an upgrade. */
    public static int autoInputItems() {
        return MACHINE_AUTO_INPUT_ITEMS.get();
    }

    /** Items a machine pushes out through each output side per move, without an upgrade. */
    public static int autoOutputItems() {
        return MACHINE_AUTO_OUTPUT_ITEMS.get();
    }

    /** Whether upgrades make machines move more items per move. */
    public static boolean autoTransferScalesWithUpgrades() {
        return MACHINE_AUTO_TRANSFER_SCALES_WITH_UPGRADES.get();
    }

    /** Whether the Tinkering Table's padlocked essence slots refuse essence (see {@code TinkeringTableRules}). */
    public static boolean tinkeringTableLockedSlotsTakeNoEssence() {
        return on(TINKERING_TABLE_CHANGES_ENABLED) && TINKERING_TABLE_LOCKED_SLOTS_TAKE_NO_ESSENCE.get();
    }

    /** Whether the Tinkering Table keeps out items with nothing to put in them (see {@code TinkeringTableRules}). */
    public static boolean tinkeringTableRejectsItemsWithoutSlots() {
        return on(TINKERING_TABLE_CHANGES_ENABLED) && TINKERING_TABLE_REJECT_ITEMS_WITHOUT_SLOTS.get();
    }

    /** Whether the Tinkering Table's screen is laid out anew (see {@code TinkeringTableLayout}). */
    public static boolean tinkeringTableRearrangesScreen() {
        return on(TINKERING_TABLE_CHANGES_ENABLED) && TINKERING_TABLE_REARRANGE_SCREEN.get();
    }

    /** Whether MA's Tinkering Table is taken out of the game (see {@code HiddenTinkeringTable}). */
    public static boolean tinkeringTableHidden() {
        return on(TINKERING_TABLE_CHANGES_ENABLED) && TINKERING_TABLE_HIDE_TABLE.get();
    }

    /** Whether the Augmenting Table is in the game and placed ones open. */
    public static boolean augmentingTableEnabled() {
        return on(AUGMENTING_TABLE_ENABLED);
    }

    /** Whether the Augmenting Table shows the augment slots no augment can usefully fill in red. */
    public static boolean augmentingTableWarnsUnfillableSlots() {
        return on(AUGMENTING_TABLE_ENABLED) && AUGMENTING_TABLE_WARN_UNFILLABLE.get();
    }

    /** Whether the Augmenting Table shows the augments that do nothing, since they don't stack with another on, in amber. */
    public static boolean augmentingTableWarnsNonStacking() {
        return on(AUGMENTING_TABLE_ENABLED) && AUGMENTING_TABLE_WARN_NON_STACKING.get();
    }

    /** Whether hovering over an empty augment slot of the Augmenting Table lists the augments that can go in it. */
    public static boolean augmentingTableListsAugments() {
        return on(AUGMENTING_TABLE_ENABLED) && AUGMENTING_TABLE_LIST_AUGMENTS.get();
    }

    /** Whether that list also names the augments that fit but would do nothing, rather than only counting them. */
    public static boolean augmentingTableListsIdleAugments() {
        return augmentingTableListsAugments() && AUGMENTING_TABLE_LIST_IDLE_AUGMENTS.get();
    }

    /** Whether augment tooltips say whether their kind stacks (see {@code AugmentStackingTooltips}). */
    public static boolean augmentStackingTooltipsEnabled() {
        return on(AUGMENT_STACKING_ENABLED);
    }

    /** Whether, of two Strength or two Absorption augments, the higher one works rather than the earlier one. */
    public static boolean highestAugmentWins() {
        return listed(ConfigSections.AUGMENT_STACKING) && AUGMENT_HIGHEST_WINS.get();
    }

    /** The color of the values in Awakened Supremium tooltips, as RGB, or empty to leave them red. */
    public static OptionalInt awakenedSupremiumTooltipColor() {
        if (!on(AWAKENED_SUPREMIUM_ORANGE_ENABLED))
            return OptionalInt.empty();

        return OptionalInt.of(Integer.parseInt(AWAKENED_SUPREMIUM_ORANGE_COLOR.get().substring(1), 16));
    }

    /** The mods whose items' tooltip lines lose the full stop at their end, or none when the option is off. */
    public static Set<String> tooltipFullStopMods() {
        return on(TOOLTIP_FULL_STOPS_ENABLED) ? Set.copyOf(TOOLTIP_FULL_STOPS_MODS.get()) : Set.of();
    }

    /** Whether a filled watering can shows its water along the top (see {@code WateringCanFilled}). */
    public static boolean wateringCansShowFilled() {
        return on(WATERING_CAN_CHANGES_ENABLED) && WATERING_CAN_SHOW_FILLED.get();
    }

    /** Whether watering cans show sparkles on the plants they tick (see {@code WateringCanGrowthParticles}). */
    public static boolean wateringCansShowGrowthParticles() {
        return on(WATERING_CAN_CHANGES_ENABLED) && WATERING_CAN_GROWTH_PARTICLES.get();
    }

    /** Whether the sparkles leave out fully grown plants and ground blocks such as grass. */
    public static boolean wateringCanParticlesOnlyOnGrowingPlants() {
        return WATERING_CAN_PARTICLES_ONLY_GROWING.get();
    }

    /** Sparkles on each plant per growth tick. */
    public static int wateringCanParticleCount() {
        return WATERING_CAN_PARTICLE_COUNT.get();
    }

    /** Size of the sparkles, as a fraction of bone meal's. */
    public static float wateringCanParticleSize() {
        return WATERING_CAN_PARTICLE_SIZE.get().floatValue();
    }

    /** Color of the sparkles, as 0xRRGGBB. */
    public static int wateringCanParticleColor() {
        return Integer.parseInt(WATERING_CAN_PARTICLE_COLOR.get().substring(1), 16);
    }

    /** Whether the watering sound plays softer (see {@code WateringCanSoundLevels}). */
    public static boolean wateringCansSofterSound() {
        return on(WATERING_CAN_CHANGES_ENABLED) && WATERING_CAN_SOFTER_SOUND.get();
    }

    /** Volume of the softer watering sound. */
    public static float wateringCanSoundVolume() {
        return WATERING_CAN_SOUND_VOLUME.get().floatValue();
    }

    /** Pitch of the softer watering sound. */
    public static float wateringCanSoundPitch() {
        return WATERING_CAN_SOUND_PITCH.get().floatValue();
    }

    /** Ticks the softer watering sound takes to fade in. */
    public static int wateringCanSoundFadeInTicks() {
        return WATERING_CAN_SOUND_FADE_IN_TICKS.get();
    }

    /** Whether using an empty watering can says to fill it first (see {@code EmptyWateringCanMessage}). */
    public static boolean wateringCansShowEmptyMessage() {
        return on(WATERING_CAN_CHANGES_ENABLED) && WATERING_CAN_EMPTY_MESSAGE.get();
    }

    /** Whether the worn Awakened Supremium chestplate has shoulder plates (see {@code ShoulderPlateLayer}). */
    public static boolean awakenedSupremiumShoulderPlates() {
        return on(DETAILED_ARMOR_ENABLED) && DETAILED_ARMOR_SHOULDER_PLATES.get();
    }

    /** Whether the worn Awakened Supremium helmet is drawn reshaped (see {@code RingedHelmetLayer}). */
    public static boolean awakenedSupremiumRingedHelmet() {
        return on(DETAILED_ARMOR_ENABLED) && DETAILED_ARMOR_RINGED_HELMET.get();
    }

    /** Whether the worn Awakened Supremium chestplate is drawn reshaped (see {@code ChainmailChestplateLayer}). */
    public static boolean awakenedSupremiumChainmailChestplate() {
        return on(DETAILED_ARMOR_ENABLED) && DETAILED_ARMOR_CHAINMAIL_CHESTPLATE.get();
    }

    /** Whether the worn Awakened Supremium leggings are drawn reshaped (see {@code PlatedLeggingsLayer}). */
    public static boolean awakenedSupremiumPlatedLeggings() {
        return on(DETAILED_ARMOR_ENABLED) && DETAILED_ARMOR_PLATED_LEGGINGS.get();
    }

    /** Whether the worn Awakened Supremium boots are drawn reshaped (see {@code RingedBootsLayer}). */
    public static boolean awakenedSupremiumRingedBoots() {
        return on(DETAILED_ARMOR_ENABLED) && DETAILED_ARMOR_RINGED_BOOTS.get();
    }

    /** Whether the worn Awakened Supremium helmet has horns (see {@code HelmetHornLayer}). */
    public static boolean awakenedSupremiumHorns() {
        return on(DETAILED_ARMOR_ENABLED) && DETAILED_ARMOR_HORNS.get();
    }

    public static boolean isAgradditionsInstalled() {
        return ModList.get().isLoaded("mysticalagradditions");
    }

    public static boolean isAutomationInstalled() {
        return ModList.get().isLoaded("mysticalautomation");
    }
}
