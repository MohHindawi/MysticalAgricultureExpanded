package com.mysticalagricultureexpanded.config;

import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import net.minecraft.ChatFormatting;

/**
 * The Dense Growth Accelerator tiers, one per MA Growth Accelerator. The blocks, their config sections and their
 * feature flags are all built from this list.
 */
public enum DenseAcceleratorTier {
    INFERIUM("inferium", 1, CropTier.ONE),
    PRUDENTIUM("prudentium", 2, CropTier.TWO),
    TERTIUM("tertium", 3, CropTier.THREE),
    IMPERIUM("imperium", 4, CropTier.FOUR),
    SUPREMIUM("supremium", 5, CropTier.FIVE),
    AWAKENED_SUPREMIUM("awakened_supremium", 6, CropTier.FIVE);

    private final String name;
    private final int defaultRange;
    private final CropTier cropTier;

    DenseAcceleratorTier(String name, int defaultRange, CropTier cropTier) {
        this.name = name;
        this.defaultRange = defaultRange;
        this.cropTier = cropTier;
    }

    /** Lowercase tier name, e.g. {@code awakened_supremium}. Used for config keys. */
    public String getName() {
        return this.name;
    }

    /** Registry name of this tier's block, e.g. {@code dense_inferium_growth_accelerator}. */
    public String getBlockName() {
        return "dense_" + this.name + "_growth_accelerator";
    }

    /** MA's range for this tier (9, 18, 27, 36, 45, 54) divided by 9. */
    public int getDefaultRange() {
        return this.defaultRange;
    }

    public ChatFormatting getTextColor() {
        return this.cropTier.getTextColor();
    }
}
