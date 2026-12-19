package com.mysticalagricultureexpanded.init;

import com.blakebr0.cucumber.util.FeatureFlagDisplayItemGenerator;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.config.ModFeatureFlags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MysticalAgricultureExpanded.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = REGISTRY.register("creative_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + MysticalAgricultureExpanded.MOD_ID))
            // TODO: swap to one of our own items once we have one
            .icon(() -> new ItemStack(BuiltInRegistries.ITEM.getValue(MysticalAgricultureAPI.resource("inferium_essence"))))
            .displayItems(FeatureFlagDisplayItemGenerator.create((_, output) -> {
                // Everything we register shows up here in registration order, except items whose feature is turned
                // off in the config (see FeatureGated).
                ModItems.REGISTRY.getEntries().forEach(item -> output.accept(item, ModFeatureFlags.forItem(item.get())));
            }))
            .build());
}
