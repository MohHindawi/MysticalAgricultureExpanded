package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registry.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<Item, Item> EXAMPLE_ITEM = REGISTRY.register("example_item", BaseItem::new);
 * }</pre>
 * Note: seeds/essences for crops added through {@link com.mysticalagricultureexpanded.lib.ModCrops} are registered by
 * Mystical Agriculture itself (in the {@code mysticalagriculture} namespace), not here.
 */
public final class ModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(Registries.ITEM, MysticalAgricultureExpanded.MOD_ID);

    // register block items first, for class load order purposes
    static {
        ModBlocks.BLOCK_ITEMS.forEach(REGISTRY::register);
    }
}
