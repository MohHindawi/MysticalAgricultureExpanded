package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Recipe type registry.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<RecipeType<?>, RecipeType<IExampleRecipe>> EXAMPLE =
 *         REGISTRY.register("example", () -> RecipeType.simple(MysticalAgricultureExpanded.resource("example")));
 * }</pre>
 * If the client needs the recipes (JEI, client-side previews), also send them in an OnDatapackSyncEvent listener,
 * like Mystical Agriculture's ModRecipeTypes#onDatapackSync.
 */
public final class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> REGISTRY = DeferredRegister.create(Registries.RECIPE_TYPE, MysticalAgricultureExpanded.MOD_ID);
}
