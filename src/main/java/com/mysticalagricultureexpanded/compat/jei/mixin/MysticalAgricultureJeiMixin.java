package com.mysticalagricultureexpanded.compat.jei.mixin;

import com.blakebr0.mysticalagriculture.compat.jei.JeiCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.client.MachineScreenLayout;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Moves the recipe click areas MA's JEI plugin puts on its machine screens' progress arrows along with the arrows
 * ({@link MachineScreenLayout}), so a click on the output slot isn't taken for one. Only applied with JEI installed.
 */
@Mixin(JeiCompat.class)
public abstract class MysticalAgricultureJeiMixin {
    @WrapOperation(method = "registerGuiHandlers", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/registration/IGuiHandlerRegistration;addRecipeClickArea(Ljava/lang/Class;IIII[Lmezz/jei/api/recipe/types/IRecipeType;)V"))
    private void mysticalagricultureexpanded$moveClickArea(IGuiHandlerRegistration registration, Class<?> screen, int x, int y,
            int width, int height, IRecipeType<?>[] recipeTypes, Operation<Void> original) {
        original.call(registration, screen, MachineScreenLayout.workX(screen, x), MachineScreenLayout.workY(screen, y), width, height,
                recipeTypes);
    }
}
