package com.mysticalagricultureexpanded.init;

import com.mysticalagricultureexpanded.MysticalAgricultureExpanded;
import com.mysticalagricultureexpanded.block.entity.AugmentingTableBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Block entity registry.
 * <p>
 * Example:
 * <pre>{@code
 * public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExampleTileEntity>> EXAMPLE =
 *         register("example", ExampleTileEntity::new, () -> new Block[] { ModBlocks.EXAMPLE_BLOCK.get() });
 * }</pre>
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MysticalAgricultureExpanded.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AugmentingTableBlockEntity>> AUGMENTING_TABLE =
            register("augmenting_table", AugmentingTableBlockEntity::new, () -> new Block[] { ModBlocks.AUGMENTING_TABLE.get() });

    private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(String name, BlockEntityType.BlockEntitySupplier<T> tile, Supplier<Block[]> blocks) {
        return REGISTRY.register(name, () -> new BlockEntityType<>(tile, blocks.get()));
    }
}
