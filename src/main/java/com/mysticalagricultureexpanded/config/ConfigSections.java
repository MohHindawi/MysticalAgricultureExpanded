package com.mysticalagricultureexpanded.config;

import java.util.List;

/**
 * The config file's name, its sections' (one per feature) and {@code General.onlyEnable}'s. Shared by
 * {@link ModConfigs} and {@link FeatureMixinPlugin}, which reads the file before the config is loaded, so this class
 * references nothing else.
 */
public final class ConfigSections {
    /** The file, in the config folder. */
    public static final String FILE_NAME = "mysticalagricultureexpanded-common.toml";
    public static final String GENERAL = "General";
    public static final String ONLY_ENABLE = "onlyEnable";

    public static final String GROWTH_ACCELERATORS = "GrowthAccelerators";
    public static final String DENSE_GROWTH_ACCELERATORS = "DenseGrowthAccelerators";
    public static final String MACHINES = "Machines";
    public static final String TINKERING_TABLE = "TinkeringTable";
    public static final String AUGMENTING_TABLE = "AugmentingTable";
    public static final String AUGMENT_STACKING = "AugmentStacking";
    public static final String AWAKENED_SUPREMIUM_COLOR = "AwakenedSupremiumColor";
    public static final String TOOLTIP_FULL_STOPS = "TooltipFullStops";
    public static final String WATERING_CANS = "WateringCans";
    public static final String DETAILED_ARMOR = "DetailedArmor";

    /** Every feature's section, in the order of the file. */
    public static final List<String> FEATURES = List.of(GROWTH_ACCELERATORS, DENSE_GROWTH_ACCELERATORS, MACHINES, TINKERING_TABLE,
            AUGMENTING_TABLE, AUGMENT_STACKING, AWAKENED_SUPREMIUM_COLOR, TOOLTIP_FULL_STOPS, WATERING_CANS, DETAILED_ARMOR);

    private ConfigSections() { }

    /**
     * Whether a feature's section is allowed on by {@code General.onlyEnable}: when the list is empty every section is,
     * else only those it names.
     */
    public static boolean listed(List<?> onlyEnable, String section) {
        return onlyEnable.isEmpty() || onlyEnable.contains(section);
    }
}
