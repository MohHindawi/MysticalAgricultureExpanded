package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Block entity registry. Features register their block entities here with {@link #register}.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExampleTileEntity>> EXAMPLE =
 *         ModBlockEntities.register("example", ExampleTileEntity::new, () -> new Block[] { EXAMPLE_BLOCK.get() });
 * }</pre>
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MysticalAgricultureExpanded.MOD_ID);

    private ModBlockEntities() { }

    public static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(String name, BlockEntityType.BlockEntitySupplier<T> tile, Supplier<Block[]> blocks) {
        return REGISTRY.register(name, () -> new BlockEntityType<>(tile, blocks.get()));
    }
}
