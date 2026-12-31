package com.mysticalagricultureexpanded.feature.machine.compat.jei.mixin;

import com.blakebr0.mysticalagriculture.compat.jei.JeiCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.feature.machine.compat.jei.RecipeClickAreas;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Adds the recipe click areas MA's JEI plugin puts on its machine screens' progress arrows as {@link RecipeClickAreas}:
 * moved along with the arrows, so a click on the output slot isn't taken for one, and off under the Sides panel. Only
 * applied with JEI installed.
 */
@Mixin(JeiCompat.class)
public abstract class MysticalAgricultureJeiMixin {
    @WrapOperation(method = "registerGuiHandlers", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/registration/IGuiHandlerRegistration;addRecipeClickArea(Ljava/lang/Class;IIII[Lmezz/jei/api/recipe/types/IRecipeType;)V"))
    private void mysticalagricultureexpanded$addClickArea(IGuiHandlerRegistration registration, Class<?> screen, int x, int y,
            int width, int height, IRecipeType<?>[] recipeTypes, Operation<Void> original) {
        RecipeClickAreas.add(registration, screen, x, y, width, height, recipeTypes);
    }
}
