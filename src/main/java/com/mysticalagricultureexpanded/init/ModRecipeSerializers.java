package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Recipe serializer registry.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> EXAMPLE =
 *         REGISTRY.register("example", () -> ExampleRecipe.SERIALIZER);
 * }</pre>
 */
public final class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(Registries.RECIPE_SERIALIZER, MysticalAgricultureExpanded.MOD_ID);
}
