package com.mysticalagricultureexpanded.lib;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.lib.PluginConfig;
import com.blakebr0.mysticalagriculture.api.registry.IAugmentRegistry;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import com.blakebr0.mysticalagriculture.api.registry.IMobSoulTypeRegistry;

import static com.mysticalagricultureexpanded.MysticalAgricultureExpanded.MOD_ID;

/**
 * Our hook into Mystical Agriculture's plugin API. MA finds this class by scanning for
 * {@link MysticalAgriculturePlugin} and instantiates it from its own mod constructor, so keep this class (and anything
 * it touches during class-load) free of references to our own DeferredRegister contents.
 * <p>
 * Call order: configure + register mob soul types (MA constructor), post-register mob soul types,
 * then crops/tiers/types and augments during registry events, followed by their post-register hooks.
 */
@MysticalAgriculturePlugin
public final class ModCorePlugin implements IMysticalAgriculturePlugin {
    @Override
    public void configure(PluginConfig config) {
        config.setModId(MOD_ID);
        // MA auto-generates crafting/infusion/reprocessor recipes for each crop's seeds.
        // Disable these if we'd rather ship hand-written recipes, e.g.:
        // config.disableDynamicSeedCraftingRecipes();
        // config.disableDynamicSeedInfusionRecipes();
        // config.disableDynamicSeedReprocessingRecipes();
    }

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        ModCropTiers.onRegisterCrops(registry);
        ModCrops.onRegisterCrops(registry);
    }

    @Override
    public void onPostRegisterCrops(ICropRegistry registry) {
        ModCropTiers.onPostRegisterCrops(registry);
        ModCrops.onPostRegisterCrops(registry);
    }

    @Override
    public void onRegisterAugments(IAugmentRegistry registry) {
        ModAugments.onRegisterAugments(registry);
    }

    @Override
    public void onPostRegisterAugments(IAugmentRegistry registry) {
        ModAugments.onPostRegisterAugments(registry);
    }

    @Override
    public void onRegisterMobSoulTypes(IMobSoulTypeRegistry registry) {
        ModMobSoulTypes.onRegisterMobSoulTypes(registry);
    }

    @Override
    public void onPostRegisterMobSoulTypes(IMobSoulTypeRegistry registry) {
        ModMobSoulTypes.onPostRegisterMobSoulTypes(registry);
    }
}
