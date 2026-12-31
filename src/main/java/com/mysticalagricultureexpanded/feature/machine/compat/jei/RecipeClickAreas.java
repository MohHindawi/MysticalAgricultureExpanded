package com.mysticalagricultureexpanded.feature.machine.compat.jei;

import com.mysticalagricultureexpanded.feature.machine.client.MachineScreenLayout;
import com.mysticalagricultureexpanded.feature.machine.client.SidesPanel;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.Collection;
import java.util.List;

/**
 * The recipe click areas MA's and Mystical Automation's JEI plugins put on their machine screens' progress arrows, as
 * {@link IGuiHandlerRegistration#addRecipeClickArea} makes them, but moved with the arrows ({@link MachineScreenLayout})
 * and gone while the screen's {@link SidesPanel} covers them. Only loaded with JEI installed.
 */
public final class RecipeClickAreas {
    private RecipeClickAreas() { }

    /** Adds a click area at {@code x}, {@code y} of the mod's screen, before it's rearranged. */
    @SuppressWarnings("unchecked")
    public static void add(IGuiHandlerRegistration registration, Class<?> screen, int x, int y, int width, int height,
                           IRecipeType<?>... recipeTypes) {
        var area = IGuiClickableArea.createBasic(MachineScreenLayout.workX(screen, x), MachineScreenLayout.workY(screen, y),
                width, height, recipeTypes);

        registration.<AbstractContainerScreen<?>>addGuiContainerHandler((Class<? extends AbstractContainerScreen<?>>) screen,
                new IGuiContainerHandler<AbstractContainerScreen<?>>() {
                    @Override
                    public Collection<IGuiClickableArea> getGuiClickableAreas(AbstractContainerScreen<?> containerScreen, double mouseX,
                                                                              double mouseY) {
                        return SidesPanel.isOpenOn(containerScreen) ? List.of() : List.of(area);
                    }
                });
    }
}
