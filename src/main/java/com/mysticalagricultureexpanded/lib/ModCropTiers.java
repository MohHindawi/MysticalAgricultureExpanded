package com.mysticalagricultureexpanded.lib;

import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;

/**
 * Crop tiers added through the MA API. MA ships tiers 1-5 plus ELEMENTAL ({@code CropTier.ONE} ... {@code CropTier.FIVE});
 * Mystical Agradditions adds {@code mysticalagradditions:6}. New tiers need a farmland block and an essence item,
 * wired up in {@link #onPostRegisterCrops} (our blocks/items are not registered yet when {@link #onRegisterCrops} runs).
 * <p>
 * Example:
 * <pre>{@code
 * public static final CropTier SEVEN = new CropTier(MysticalAgricultureExpanded.resource("7"), 7, 0x123456, ChatFormatting.LIGHT_PURPLE);
 * }</pre>
 */
public final class ModCropTiers {
    public static void onRegisterCrops(ICropRegistry registry) {
        // registry.registerTier(SEVEN);
    }

    public static void onPostRegisterCrops(ICropRegistry registry) {
        // SEVEN.setFarmlandBlock(ModBlocks.EXAMPLE_FARMLAND).setEssenceItem(ModItems.EXAMPLE_ESSENCE);
    }
}
