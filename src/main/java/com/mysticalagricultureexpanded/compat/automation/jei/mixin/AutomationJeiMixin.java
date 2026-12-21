package com.mysticalagricultureexpanded.compat.automation.jei.mixin;

import com.blakebr0.mysticalautomation.compat.jei.JeiCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mysticalagricultureexpanded.client.MachineScreenLayout;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Moves the recipe click areas Mystical Automation's JEI plugin puts on its machine screens' progress arrows along with
 * the arrows ({@link MachineScreenLayout}). Only applied with both Mystical Automation and JEI installed.
 */
@Mixin(JeiCompat.class)
public abstract class AutomationJeiMixin {
    @WrapOperation(method = "registerGuiHandlers", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/registration/IGuiHandlerRegistration;addRecipeClickArea(Ljava/lang/Class;IIII[Lmezz/jei/api/recipe/types/IRecipeType;)V"))
    private void mysticalagricultureexpanded$moveClickArea(IGuiHandlerRegistration registration, Class<?> screen, int x, int y,
            int width, int height, IRecipeType<?>[] recipeTypes, Operation<Void> original) {
        original.call(registration, screen, MachineScreenLayout.workX(screen, x), MachineScreenLayout.workY(screen, y), width, height,
                recipeTypes);
    }
}
