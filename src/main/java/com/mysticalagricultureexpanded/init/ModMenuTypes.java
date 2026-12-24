package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.menu.AugmentingTableMenu;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Menu (container) registry.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<MenuType<?>, MenuType<ExampleContainer>> EXAMPLE = REGISTRY.register("example",
 *         () -> new MenuType<>((IContainerFactory<ExampleContainer>) ExampleContainer::new, FeatureFlagSet.of()));
 * }</pre>
 * Screens are bound in {@link com.mysticalagricultureexpanded.client.ModClientEvents#onRegisterMenuScreens}.
 */
public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, MysticalAgricultureExpanded.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<AugmentingTableMenu>> AUGMENTING_TABLE = REGISTRY.register("augmenting_table",
            () -> new MenuType<>((IContainerFactory<AugmentingTableMenu>) AugmentingTableMenu::new, FeatureFlagSet.of()));
}
