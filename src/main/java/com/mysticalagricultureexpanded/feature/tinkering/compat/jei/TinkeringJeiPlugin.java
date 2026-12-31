package com.mysticalagricultureexpanded.feature.tinkering.compat.jei;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.feature.tinkering.HiddenTinkeringTable;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

/** Hides MA's Tinkering Table in JEI while it's hidden. Only loaded when JEI is installed. */
@JeiPlugin
public final class TinkeringJeiPlugin implements IModPlugin {
    public static final Identifier UID = MysticalAgricultureExpanded.resource("tinkering");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        var hidden = HiddenTinkeringTable.hiddenStacks();
        if (!hidden.isEmpty())
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hidden);
    }
}
