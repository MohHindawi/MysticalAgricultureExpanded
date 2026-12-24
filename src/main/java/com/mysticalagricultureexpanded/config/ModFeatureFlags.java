package com.mysticalagricultureexpanded.config;

import com.blakebr0.cucumber.util.FeatureFlag;
import com.blakebr0.cucumber.util.FeatureFlags;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.lib.DenseAcceleratorTier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Cucumber feature flags: named on/off switches backed by config values. Cucumber class-loads every
 * {@code @FeatureFlags} class at startup so the flags exist before recipes and creative tabs are built.
 * <p>
 * A flag can gate:
 * <ul>
 *   <li>creative tab entries: {@code output.accept(ModItems.X, ModFeatureFlags.X)}</li>
 *   <li>recipes, via a load condition: {@code "neoforge:conditions": [{ "type": "cucumber:feature_flag", "flag": "mysticalagricultureexpanded:x" }]}</li>
 *   <li>code paths: {@code if (ModFeatureFlags.X.isEnabled()) ...}</li>
 * </ul>
 * MA's own flags can be referenced with {@code FeatureFlag.from(MysticalAgricultureAPI.resource("..."))}.
 */
@FeatureFlags
public final class ModFeatureFlags {
    /** One flag per tier, named after its block (e.g. {@code mysticalagricultureexpanded:dense_inferium_growth_accelerator}). */
    private static final Map<DenseAcceleratorTier, FeatureFlag> DENSE_ACCELERATORS = createDenseAcceleratorFlags();

    /** On while MA's Tinkering Table is kept in the game; gates its recipe, which this mod overrides. */
    public static final FeatureFlag TINKERING_TABLE = FeatureFlag.create(MysticalAgricultureExpanded.resource("tinkering_table"), () -> !ModConfigs.tinkeringTableHidden());

    /** On while the Augmenting Table is enabled; gates its recipe, creative tab entry and JEI entry. */
    public static final FeatureFlag AUGMENTING_TABLE = FeatureFlag.create(MysticalAgricultureExpanded.resource("augmenting_table"), ModConfigs::augmentingTableEnabled);

    private static final FeatureFlag[] NONE = new FeatureFlag[0];

    private ModFeatureFlags() { }

    public static FeatureFlag denseAccelerator(DenseAcceleratorTier tier) {
        return DENSE_ACCELERATORS.get(tier);
    }

    /** The flags an item needs enabled to be shown: its own, or its block's (see {@link FeatureGated}). */
    public static FeatureFlag[] forItem(Item item) {
        if (item instanceof FeatureGated gated) return new FeatureFlag[] { gated.getFeatureFlag() };
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof FeatureGated gated) return new FeatureFlag[] { gated.getFeatureFlag() };
        return NONE;
    }

    private static Map<DenseAcceleratorTier, FeatureFlag> createDenseAcceleratorFlags() {
        var flags = new EnumMap<DenseAcceleratorTier, FeatureFlag>(DenseAcceleratorTier.class);
        for (var tier : DenseAcceleratorTier.values()) {
            flags.put(tier, FeatureFlag.create(MysticalAgricultureExpanded.resource(tier.getBlockName()), () -> ModConfigs.isDenseAcceleratorEnabled(tier)));
        }
        return Collections.unmodifiableMap(flags);
    }
}
