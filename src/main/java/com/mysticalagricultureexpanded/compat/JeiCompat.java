package com.mysticalagricultureexpanded.compat;

import com.blakebr0.cucumber.util.FeatureFlag;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.client.RedstoneModeTab;
import com.mysticalagricultureexpanded.config.ModFeatureFlags;
import com.mysticalagricultureexpanded.init.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;

/**
 * JEI integration. JEI discovers this via {@link JeiPlugin}; the class is only loaded when JEI is installed,
 * since JEI is a compileOnly dependency.
 */
@JeiPlugin
public final class JeiCompat implements IModPlugin {
    public static final Identifier UID = MysticalAgricultureExpanded.resource("jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
    }

    /** Keeps JEI's overlays off the redstone mode tab next to machine screens. */
    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(AbstractContainerScreen.class, new IGuiContainerHandler<AbstractContainerScreen<?>>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(AbstractContainerScreen<?> screen) {
                return screen.children().stream()
                        .filter(RedstoneModeTab.class::isInstance)
                        .map(child -> ((RedstoneModeTab) child).area())
                        .toList();
            }
        });
    }

    /** Hides items whose feature is turned off in the config, the same ones the creative tab leaves out. */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        var disabled = ModItems.REGISTRY.getEntries().stream()
                .filter(item -> !Arrays.stream(ModFeatureFlags.forItem(item.get())).allMatch(FeatureFlag::isEnabled))
                .map(item -> new ItemStack(item.get()))
                .toList();

        if (!disabled.isEmpty()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, disabled);
        }
    }
}
