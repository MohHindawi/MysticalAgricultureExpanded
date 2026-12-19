package com.mysticalagricultureexpanded.lib;

import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.Arrays;

/**
 * Crops added through the MA API. MA registers the crop block, seeds and essence for each crop under the
 * {@code mysticalagriculture} namespace (e.g. {@code mysticalagriculture:example_seeds}), so their blockstate, model
 * and texture files go under {@code assets/mysticalagriculture/}, while the name goes in our lang file as
 * {@code crop.mysticalagricultureexpanded.<name>}.
 * <p>
 * Example:
 * <pre>{@code
 * public static final Crop EXAMPLE = new Crop(MysticalAgricultureExpanded.resource("example"), CropTier.THREE, CropType.RESOURCE,
 *         0xFFAA00, LazyIngredient.tag("c:ingots/example"));
 * }</pre>
 */
public final class ModCrops {
    // in dev, register every crop regardless of which compat mods are installed, so they can all be tested
    private static final boolean DEBUG = !FMLEnvironment.isProduction();

    public static void onRegisterCrops(ICropRegistry registry) {
        // registry.register(EXAMPLE);
        // registry.register(withRequiredMods(EXAMPLE, "somemod"));
    }

    public static void onPostRegisterCrops(ICropRegistry registry) {
        // modify our crops (or other mods' crops) after everything is registered, e.g. set crux blocks:
        // EXAMPLE.setCruxBlock(ModBlocks.EXAMPLE_CRUX);
    }

    /** Disables the crop unless at least one of the given mods is loaded. */
    private static Crop withRequiredMods(Crop crop, String... mods) {
        if (DEBUG) return crop;

        var enabled = Arrays.stream(mods).anyMatch(ModList.get()::isLoaded);
        return crop.setEnabled(enabled);
    }
}
