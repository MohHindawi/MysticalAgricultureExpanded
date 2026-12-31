package com.mysticalagricultureexpanded.feature.machine.compat.jei;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.feature.machine.client.MachineTab;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;

import java.util.List;

/** Keeps JEI's overlays off the tabs on top of machine screens. Only loaded when JEI is installed. */
@JeiPlugin
public final class MachineJeiPlugin implements IModPlugin {
    public static final Identifier UID = MysticalAgricultureExpanded.resource("machines");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGenericGuiContainerHandler(AbstractContainerScreen.class, new IGuiContainerHandler<AbstractContainerScreen<?>>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(AbstractContainerScreen<?> screen) {
                return screen.children().stream()
                        .filter(MachineTab.class::isInstance)
                        .map(child -> ((MachineTab) child).area())
                        .toList();
            }
        });
    }
}
