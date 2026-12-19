package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data component registry (per-ItemStack data, replaces item NBT).
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE = REGISTRY.register("charge",
 *         () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.INT).build());
 * }</pre>
 */
public final class ModDataComponentTypes {
    public static final DeferredRegister<DataComponentType<?>> REGISTRY = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MysticalAgricultureExpanded.MOD_ID);
}
