package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Menu (container) registry. Features register their menus here and bind their screens on the client.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<MenuType<?>, MenuType<ExampleContainer>> EXAMPLE = ModMenuTypes.REGISTRY.register("example",
 *         () -> new MenuType<>((IContainerFactory<ExampleContainer>) ExampleContainer::new, FeatureFlagSet.of()));
 * }</pre>
 */
public final class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, MysticalAgricultureExpanded.MOD_ID);

    private ModMenuTypes() { }
}
